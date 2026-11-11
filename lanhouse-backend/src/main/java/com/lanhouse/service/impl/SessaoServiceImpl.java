package com.lanhouse.service.impl;

import com.lanhouse.dto.request.SessaoRequestDTO;
import com.lanhouse.dto.response.SessaoResponseDTO;
import com.lanhouse.exception.EstadoInvalidoException;
import com.lanhouse.exception.RecursoNaoEncontradoException;
import com.lanhouse.mapper.SessaoMapper;
import com.lanhouse.model.entity.PC;
import com.lanhouse.model.entity.SaldoTempo;
import com.lanhouse.model.entity.Sessao;
import com.lanhouse.model.entity.Usuario;
import com.lanhouse.model.enums.CategoriaPC;
import com.lanhouse.model.enums.StatusPC;
import com.lanhouse.repository.PcRepository;
import com.lanhouse.repository.SaldoTempoRepository;
import com.lanhouse.repository.SessaoRepository;
import com.lanhouse.repository.UsuarioRepository;
import com.lanhouse.service.SessaoService;
import com.lanhouse.websocket.PcWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessaoServiceImpl implements SessaoService {

    private final SessaoRepository sessaoRepository;
    private final PcRepository pcRepository;
    private final UsuarioRepository usuarioRepository;
    private final SaldoTempoRepository saldoTempoRepository;
    private final PcWebSocketHandler pcWebSocketHandler;
    private final TaskScheduler taskScheduler;

    private final Map<Long, ScheduledFuture<?>> agendamentosPorSessao = new ConcurrentHashMap<>();

    @Override
    @Transactional(readOnly = true)
    public List<SessaoResponseDTO> listarAtivas() {
        return sessaoRepository.findByAtivaTrue().stream()
                .map(SessaoMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessaoResponseDTO> listarHistorico() {
        return sessaoRepository.findAll().stream()
                .map(SessaoMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessaoResponseDTO> buscarHistoricoPorUsuario(Long id) {
        return sessaoRepository.findByUsuarioId(id).stream()
                .map(SessaoMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public SessaoResponseDTO abrirSessao(SessaoRequestDTO dto) {

        PC pc = pcRepository.findById(dto.getPcId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("PC não encontrado: id " + dto.getPcId()));

        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: id " + dto.getUsuarioId()));

        if (pc.getCategoria() == null || pc.getStatus() != StatusPC.LIVRE) {
            throw new EstadoInvalidoException("PC indisponível: " + pc.getNome());
        }

        if (sessaoRepository.findByUsuarioAndAtivaTrue(usuario).isPresent()) {
            throw new EstadoInvalidoException("Usuário já está em outra sessão ativa: " + usuario.getId());
        }

        SaldoTempo saldoTempo = saldoTempoRepository.findByUsuarioAndCategoria(usuario, pc.getCategoria())
                .orElse(null);

        if (saldoTempo == null || saldoTempo.getMinutosDisponiveis() <= 0) {
            throw new EstadoInvalidoException("Sem saldo de tempo disponível nessa categoria: " + usuario.getId());
        }

        int duracaoMinutos = saldoTempo.getMinutosDisponiveis();

        Sessao sessao = Sessao.builder()
                .pc(pc)
                .usuario(usuario)
                .inicio(LocalDateTime.now())
                .duracaoMinutos(duracaoMinutos)
                .build();
        Sessao sessaoSalva = sessaoRepository.save(sessao);

        pc.setStatus(StatusPC.EM_USO);
        pcRepository.save(pc);

        pcWebSocketHandler.enviarUnlock(pc.getNome(), duracaoMinutos);

        agendarEncerramentoAutomatico(sessaoSalva.getId(), duracaoMinutos);

        return SessaoMapper.toResponseDTO(sessaoSalva);
    }

    @Override
    @Transactional
    public SessaoResponseDTO encerrarManualmente(Long sessaoId) {
        Sessao sessao = sessaoRepository.findById(sessaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sessão não encontrada: id " + sessaoId));

        if (!sessao.getAtiva()) {
            throw new EstadoInvalidoException("Sessão já está encerrada: id " + sessaoId);
        }

        ScheduledFuture<?> agendamento = agendamentosPorSessao.remove(sessaoId);
        if (agendamento != null) {
            agendamento.cancel(false);
        }

        Sessao sessaoEncerrada = finalizarSessao(sessao);
        return SessaoMapper.toResponseDTO(sessaoEncerrada);
    }

    // RN08: comprar um pacote durante uma sessão ativa da mesma categoria estende o
    // tempo em andamento sem interromper — "um pacote termina e outro já inicia automaticamente".
    // Pacote de categoria diferente nunca estende sessão de outra categoria (mesma regra do SaldoTempo).
    @Override
    @Transactional
    public void estenderSessaoAtiva(Long usuarioId, CategoriaPC categoria, int minutosAdicionais) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: id " + usuarioId));

        Sessao sessao = sessaoRepository.findByUsuarioAndAtivaTrue(usuario).orElse(null);
        if (sessao == null || sessao.getPc().getCategoria() != categoria) {
            return;
        }

        ScheduledFuture<?> agendamento = agendamentosPorSessao.remove(sessao.getId());
        if (agendamento != null) {
            agendamento.cancel(false);
        }

        sessao.setDuracaoMinutos(sessao.getDuracaoMinutos() + minutosAdicionais);
        Sessao sessaoSalva = sessaoRepository.save(sessao);

        agendarEncerramento(sessaoSalva.getId(), sessaoSalva.getInicio().plusMinutes(sessaoSalva.getDuracaoMinutos()));

        log.info("Sessão estendida: id {} (+{} min, nova duração {} min)",
                sessaoSalva.getId(), minutosAdicionais, sessaoSalva.getDuracaoMinutos());
    }

    @Override
    @Transactional
    public int recuperarSessoesAtivas() {
        List<Sessao> sessoesAtivas = sessaoRepository.findByAtivaTrue();
        sessoesAtivas.forEach(this::finalizarSessao);
        return sessoesAtivas.size();
    }

    @Override
    @Transactional(readOnly = true)
    public SessaoResponseDTO buscarSessaoAtivaPorUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: id " + usuarioId));

        return sessaoRepository.findByUsuarioAndAtivaTrue(usuario)
                .map(SessaoMapper::toResponseDTO)
                .orElse(null);
    }

    private void agendarEncerramentoAutomatico(Long sessaoId, int duracaoMinutos) {
        agendarEncerramento(sessaoId, LocalDateTime.now().plusMinutes(duracaoMinutos));
    }

    private void agendarEncerramento(Long sessaoId, LocalDateTime momentoDoFechamento) {
        Instant instanteDoFechamento = momentoDoFechamento.atZone(ZoneId.systemDefault()).toInstant();
        ScheduledFuture<?> future = taskScheduler.schedule(
                () -> encerrarAutomaticamente(sessaoId),
                instanteDoFechamento
        );
        agendamentosPorSessao.put(sessaoId, future);
    }

    private void encerrarAutomaticamente(Long sessaoId) {
        agendamentosPorSessao.remove(sessaoId);

        Sessao sessao = sessaoRepository.findById(sessaoId).orElse(null);
        if (sessao == null || !sessao.getAtiva()) {
            return;
        }

        finalizarSessao(sessao);
    }


    // Passos compartilhados entre encerramento manual e automático (RN04, RN07).
    // Também devolve pro SaldoTempo os minutos contratados e não usados (Regra 3 - pausa).
    // Assume que 'sessao' já chegou validada (existe, ativa) por quem chamou.
    private Sessao finalizarSessao(Sessao sessao) {
        PC pc = sessao.getPc();
        pcWebSocketHandler.enviarLock(pc.getNome());

        LocalDateTime agora = LocalDateTime.now();
        long minutosDecorridos = Duration.between(sessao.getInicio(), agora).toMinutes();
        int minutosNaoUsados = (int) Math.max(0, sessao.getDuracaoMinutos() - minutosDecorridos);

        saldoTempoRepository.findByUsuarioAndCategoria(sessao.getUsuario(), pc.getCategoria())
                .ifPresent(saldoTempo -> {
                    saldoTempo.setMinutosDisponiveis(minutosNaoUsados);
                    saldoTempoRepository.save(saldoTempo);
                });

        sessao.setAtiva(false);
        sessao.setFim(agora);
        Sessao sessaoSalva = sessaoRepository.save(sessao);

        pc.setStatus(StatusPC.BLOQUEADO);
        pcRepository.save(pc);

        return sessaoSalva;
    }
}