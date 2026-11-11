package com.lanhouse.mapper;

import com.lanhouse.dto.response.PacoteResponseDTO;
import com.lanhouse.model.entity.Pacote;

public class PacoteMapper {

    private PacoteMapper(){

    }

    public static PacoteResponseDTO toResponseDTO(Pacote pacote){
        return PacoteResponseDTO.builder()
                .id(pacote.getId())
                .duracao(pacote.getDuracao())
                .preco(pacote.getPreco())
                .categoria(pacote.getCategoria())
                .corujao(pacote.getCorujao())
                .build();
    }

}
