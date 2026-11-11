package com.lanhouse.service.impl;

import com.lanhouse.dto.response.PcResponseDTO;
import com.lanhouse.exception.RecursoNaoEncontradoException;
import com.lanhouse.mapper.PcMapper;
import com.lanhouse.model.entity.PC;
import com.lanhouse.model.enums.StatusPC;
import com.lanhouse.repository.PcRepository;
import com.lanhouse.service.PcService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PcServiceImpl implements PcService {

    private final PcRepository pcRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PcResponseDTO> listarTodos() {
        return pcRepository.findAll().stream()
                .map(PcMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PcResponseDTO buscarPorId(Long id) {
        PC pc = pcRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("PC não encontrado: id " + id));
        return PcMapper.toResponseDTO(pc);
    }

    @Override
    @Transactional
    public PcResponseDTO registrarOuAtualizar(String nome, String ip, StatusPC status) {
        PC pc = pcRepository.findByNome(nome).orElseGet(PC::new);
        pc.setNome(nome);
        pc.setIp(ip);
        pc.setStatus(status);
        return PcMapper.toResponseDTO(pcRepository.save(pc));
    }

    @Override
    @Transactional
    public void atualizarStatus(String nome, StatusPC novoStatus) {
        PC pc = pcRepository.findByNome(nome)
                .orElseThrow(() -> new RecursoNaoEncontradoException("PC não encontrado: nome " + nome));
        pc.setStatus(novoStatus);
        pcRepository.save(pc);
    }
}
