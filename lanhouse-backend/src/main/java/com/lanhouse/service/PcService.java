package com.lanhouse.service;

import com.lanhouse.dto.response.PcResponseDTO;
import com.lanhouse.model.enums.StatusPC;

import java.util.List;

public interface PcService {

    List<PcResponseDTO> listarTodos();

    PcResponseDTO buscarPorId(Long id);

    /**
     * Registra um PC novo ou atualiza o status de um já existente pelo nome.
     * Usado pelo WebSocketHandler quando um agente conecta (RF01).
     */
    PcResponseDTO registrarOuAtualizar(String nome, String ip, StatusPC status);

    /**
     * Atualiza apenas o status de um PC já cadastrado, buscando pelo nome.
     * Usado pelo WebSocketHandler na desconexão (RF03) e pelo SessaoService.
     */
    void atualizarStatus(String nome, StatusPC novoStatus);
}
