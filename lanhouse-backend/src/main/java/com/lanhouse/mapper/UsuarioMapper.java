package com.lanhouse.mapper;

import com.lanhouse.dto.response.UsuarioResponseDTO;
import com.lanhouse.model.entity.Usuario;

public class UsuarioMapper {

    private UsuarioMapper(){

    }

    public static UsuarioResponseDTO toResponseDTO(Usuario usuario){
        return UsuarioResponseDTO.builder()
                .id(usuario.getId())
                .nome(usuario.getNome())
                .email(usuario.getEmail())
                .saldo(usuario.getSaldo())
                .tipoUsuario(usuario.getTipoUsuario())
                .dataCadastro(usuario.getDataCadastro())
                .statusUsuario(usuario.getStatusUsuario())
                .build();
    }



}
