package com.lanhouse.mapper;

import com.lanhouse.dto.response.OperadorResponseDTO;
import com.lanhouse.model.entity.Operador;

public class OperadorMapper {

    private OperadorMapper(){

    }

    public static OperadorResponseDTO toResponseDTO(Operador operador){
        return OperadorResponseDTO.builder()
                .id(operador.getId())
                .nome(operador.getNome())
                .email(operador.getEmail())
                .build();
    }

}