package com.lanhouse.service.impl;

import com.lanhouse.dto.request.PacoteRequestDTO;
import com.lanhouse.dto.response.PacoteResponseDTO;
import com.lanhouse.dto.response.SaldoTempoResponseDTO;
import com.lanhouse.exception.EstadoInvalidoException;
import com.lanhouse.exception.RecursoNaoEncontradoException;
import com.lanhouse.mapper.PacoteMapper;
import com.lanhouse.mapper.SaldoTempoMapper;
import com.lanhouse.model.entity.Pacote;
import com.lanhouse.model.entity.SaldoTempo;
import com.lanhouse.model.entity.Usuario;
import com.lanhouse.model.enums.CategoriaPC;
import com.lanhouse.repository.PacoteRepository;
import com.lanhouse.repository.SaldoTempoRepository;
import com.lanhouse.repository.UsuarioRepository;
import com.lanhouse.service.PacoteService;
import com.lanhouse.service.SessaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PacoteServiceImpl implements PacoteService {

    private final PacoteRepository pacoteRepository;
    private final UsuarioRepository usuarioRepository;
    private final SaldoTempoRepository saldoTempoRepository;
    private final SessaoService sessaoService;

    // Corujão: janela promocional das 22h às 7h. Fora desse horário não dá pra comprar,
    // e dentro dele o cliente só recebe os minutos que ainda cabem até o fim da janela
    // (ex.: comprou às 6h50, só ganha 10 minutos mesmo que o pacote seja de 1h).
    private static final LocalTime INICIO_CORUJAO = LocalTime.of(22, 0);
    private static final LocalTime FIM_CORUJAO = LocalTime.of(7, 0);

    @Override
    @Transactional(readOnly = true)
    public List<PacoteResponseDTO> listarPorCategoria(CategoriaPC categoria) {
        // Só pacotes normais: os corujão têm endpoint próprio e ainda não são vendidos.
        return pacoteRepository.findByCategoriaAndCorujao(categoria, false).stream()
                .map(PacoteMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PacoteResponseDTO> listarCorujaoPorCategoria(CategoriaPC categoria) {
        return pacoteRepository.findByCategoriaAndCorujao(categoria, true).stream()
                .map(PacoteMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public SaldoTempoResponseDTO comprar (PacoteRequestDTO dto) {
        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + dto.getUsuarioId()));

        Pacote pacote = pacoteRepository.findById(dto.getPacoteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pacote não encontrado: " + dto.getPacoteId()));

        int minutosConcedidos = Boolean.TRUE.equals(pacote.getCorujao())
                ? calcularMinutosCorujao(pacote)
                : pacote.getDuracao();

        if (usuario.getSaldo().compareTo(pacote.getPreco()) < 0){
                throw new EstadoInvalidoException("saldo insuficiente: " + dto.getUsuarioId());
        }
        BigDecimal novoSaldo = usuario.getSaldo().subtract(pacote.getPreco());
        usuario.setSaldo(novoSaldo);
        usuarioRepository.save(usuario);
        SaldoTempo saldoTempo = saldoTempoRepository.findByUsuarioAndCategoria(usuario, pacote.getCategoria())
                .orElseGet(() -> SaldoTempo.builder()
                        .usuario(usuario)
                        .categoria(pacote.getCategoria())
                        .minutosDisponiveis(0)
                        .build());
        saldoTempo.setMinutosDisponiveis(saldoTempo.getMinutosDisponiveis() + minutosConcedidos);
        SaldoTempo saldoTempoSalvo = saldoTempoRepository.save(saldoTempo);

        sessaoService.estenderSessaoAtiva(usuario.getId(), pacote.getCategoria(), minutosConcedidos);

        return SaldoTempoMapper.toResponseDTO(saldoTempoSalvo);
    }

    /**
     * Pacote corujão só pode ser comprado dentro da janela 22h-7h, e os minutos concedidos
     * são limitados ao que ainda resta até as 7h (nunca mais do que a duração nominal do pacote).
     */
    private int calcularMinutosCorujao(Pacote pacote) {
        LocalDateTime agora = LocalDateTime.now();
        LocalTime horaAtual = agora.toLocalTime();

        boolean dentroDaJanela = horaAtual.isAfter(INICIO_CORUJAO) || horaAtual.isBefore(FIM_CORUJAO)
                || horaAtual.equals(INICIO_CORUJAO) || horaAtual.equals(FIM_CORUJAO);
        if (!dentroDaJanela) {
            throw new EstadoInvalidoException("Pacote corujão só pode ser comprado entre 22h e 7h");
        }

        LocalDateTime fimDaJanela = horaAtual.isBefore(FIM_CORUJAO) || horaAtual.equals(FIM_CORUJAO)
                ? agora.toLocalDate().atTime(FIM_CORUJAO)
                : agora.toLocalDate().plusDays(1).atTime(FIM_CORUJAO);

        long minutosAteFim = Duration.between(agora, fimDaJanela).toMinutes();
        return (int) Math.max(1, Math.min(pacote.getDuracao(), minutosAteFim));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SaldoTempoResponseDTO> listarSaldoPorUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: id " + usuarioId));

        return saldoTempoRepository.findByUsuario(usuario).stream()
                .map(SaldoTempoMapper::toResponseDTO)
                .toList();
    }
}
