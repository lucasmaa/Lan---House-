package com.lanhouse.service.impl;

import com.lanhouse.dto.request.RecargaRequestDTO;
import com.lanhouse.dto.response.RecargaResponseDTO;
import com.lanhouse.exception.RecursoNaoEncontradoException;
import com.lanhouse.mapper.RecargaMapper;
import com.lanhouse.model.entity.Recarga;
import com.lanhouse.model.entity.Usuario;
import com.lanhouse.repository.RecargaRepository;
import com.lanhouse.repository.UsuarioRepository;
import com.lanhouse.service.RecargaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecargaServiceImpl implements RecargaService {

    private final RecargaRepository recargaRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public RecargaResponseDTO criar(RecargaRequestDTO dto) {
        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: id " + dto.getUsuarioId()));

        BigDecimal novoSaldo = usuario.getSaldo().add(dto.getValor());
        usuario.setSaldo(novoSaldo);
        usuarioRepository.save(usuario);

        Recarga recarga = Recarga.builder()
                .usuario(usuario)
                .valor(dto.getValor())
                .dataHora(LocalDateTime.now())
                .operador(dto.getOperador())
                .build();
        Recarga recargaSalva = recargaRepository.save(recarga);

        return RecargaMapper.toResponseDTO(recargaSalva);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecargaResponseDTO> listarTodos() {
        return recargaRepository.findAll().stream()
                .map(RecargaMapper::toResponseDTO)
                .toList();
    }

}