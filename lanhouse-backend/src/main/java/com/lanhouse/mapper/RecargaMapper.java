package com.lanhouse.mapper;

import com.lanhouse.dto.response.RecargaResponseDTO;
import com.lanhouse.model.entity.Recarga;

public class RecargaMapper {

    private RecargaMapper(){

    }

    public static RecargaResponseDTO toResponseDTO(Recarga recarga){
        return RecargaResponseDTO.builder()
                .id(recarga.getId())
                .usuarioNome(recarga.getUsuario().getNome())
                .valor(recarga.getValor())
                .dataHora(recarga.getDataHora())
                .operador(recarga.getOperador())
                .build();
    }

}