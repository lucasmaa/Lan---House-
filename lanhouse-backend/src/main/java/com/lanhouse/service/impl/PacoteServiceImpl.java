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
import java.util.List;

@Service
@RequiredArgsConstructor
public class PacoteServiceImpl implements PacoteService {

    private final PacoteRepository pacoteRepository;
    private final UsuarioRepository usuarioRepository;
    private final SaldoTempoRepository saldoTempoRepository;
    private final SessaoService sessaoService;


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

        // Corujão ainda sem preço/duração definitivos (linhas provisórias com 0): não é vendido.
        if (Boolean.TRUE.equals(pacote.getCorujao())) {
            throw new EstadoInvalidoException("Pacote corujão ainda não está disponível para compra");
        }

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
        saldoTempo.setMinutosDisponiveis(saldoTempo.getMinutosDisponiveis() + pacote.getDuracao());
        SaldoTempo saldoTempoSalvo = saldoTempoRepository.save(saldoTempo);

        sessaoService.estenderSessaoAtiva(usuario.getId(), pacote.getCategoria(), pacote.getDuracao());

        return SaldoTempoMapper.toResponseDTO(saldoTempoSalvo);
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
