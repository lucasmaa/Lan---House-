package com.lanhouse.mapper;

import com.lanhouse.dto.response.SaldoTempoResponseDTO;
import com.lanhouse.model.entity.SaldoTempo;

public class SaldoTempoMapper {

    private SaldoTempoMapper(){

    }

    public static SaldoTempoResponseDTO toResponseDTO(SaldoTempo saldoTempo){
        return SaldoTempoResponseDTO.builder()
                .id(saldoTempo.getId())
                .minutosDisponiveis(saldoTempo.getMinutosDisponiveis())
                .usuarioNome(saldoTempo.getUsuario().getNome())
                .categoria(saldoTempo.getCategoria())
                .build();
    }

}
