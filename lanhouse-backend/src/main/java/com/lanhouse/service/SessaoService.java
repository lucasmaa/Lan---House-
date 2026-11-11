package com.lanhouse.service;

import com.lanhouse.dto.request.SessaoRequestDTO;
import com.lanhouse.dto.response.SessaoResponseDTO;
import com.lanhouse.model.enums.CategoriaPC;

import java.util.List;

public interface SessaoService {

    List<SessaoResponseDTO> listarAtivas();
    List<SessaoResponseDTO> listarHistorico();
    List<SessaoResponseDTO> buscarHistoricoPorUsuario(Long id);
    SessaoResponseDTO abrirSessao(SessaoRequestDTO dto);
    SessaoResponseDTO encerrarManualmente(Long sessaoId);
    void estenderSessaoAtiva(Long usuarioId, CategoriaPC categoria, int minutosAdicionais);
    int recuperarSessoesAtivas();
    SessaoResponseDTO buscarSessaoAtivaPorUsuario(Long usuarioId);

}
