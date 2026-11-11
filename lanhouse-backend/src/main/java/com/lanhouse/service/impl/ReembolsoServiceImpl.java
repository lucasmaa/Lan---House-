package com.lanhouse.service.impl;

import com.lanhouse.dto.request.ReembolsoRequestDTO;
import com.lanhouse.dto.response.ReembolsoResponseDTO;
import com.lanhouse.exception.EstadoInvalidoException;
import com.lanhouse.exception.RecursoNaoEncontradoException;
import com.lanhouse.mapper.ReembolsoMapper;
import com.lanhouse.model.entity.Recarga;
import com.lanhouse.model.entity.Reembolso;
import com.lanhouse.model.entity.Usuario;
import com.lanhouse.repository.RecargaRepository;
import com.lanhouse.repository.ReembolsoRepository;
import com.lanhouse.repository.UsuarioRepository;
import com.lanhouse.service.ReembolsoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReembolsoServiceImpl implements ReembolsoService {

    private final ReembolsoRepository reembolsoRepository;
    private final UsuarioRepository usuarioRepository;
    private final RecargaRepository recargaRepository;

    @Override
    @Transactional
    public ReembolsoResponseDTO estornar(ReembolsoRequestDTO dto) {
        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: id " + dto.getUsuarioId()));

        Recarga recargaOriginal = null;
        if (dto.getRecargaOriginalId() != null) {
            recargaOriginal = recargaRepository.findById(dto.getRecargaOriginalId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Recarga não encontrada: id " + dto.getRecargaOriginalId()));
        }

        if (usuario.getSaldo().compareTo(dto.getValor()) < 0) {
            throw new EstadoInvalidoException("Saldo insuficiente para estorno: " + dto.getUsuarioId());
        }

        BigDecimal novoSaldo = usuario.getSaldo().subtract(dto.getValor());
        usuario.setSaldo(novoSaldo);
        usuarioRepository.save(usuario);

        Reembolso reembolso = Reembolso.builder()
                .usuario(usuario)
                .valor(dto.getValor())
                .motivo(dto.getMotivo())
                .dataHora(LocalDateTime.now())
                .recargaOriginal(recargaOriginal)
                .build();
        Reembolso reembolsoSalvo = reembolsoRepository.save(reembolso);

        return ReembolsoMapper.toResponseDTO(reembolsoSalvo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReembolsoResponseDTO> listarTodos() {
        return reembolsoRepository.findAll().stream()
                .map(ReembolsoMapper::toResponseDTO)
                .toList();
    }

}
