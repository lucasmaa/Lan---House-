package com.lanhouse.service;

import com.lanhouse.dto.request.UsuarioAtualizacaoDTO;
import com.lanhouse.dto.request.UsuarioRequestDTO;
import com.lanhouse.dto.response.UsuarioResponseDTO;

import java.util.List;

public interface UsuarioService {

    UsuarioResponseDTO buscarPorId(Long id);
    List<UsuarioResponseDTO> buscarPorNome(String nome);
    List<UsuarioResponseDTO> listarTodos();
    UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto);
    UsuarioResponseDTO atualizar(Long id, UsuarioAtualizacaoDTO dto);

}
