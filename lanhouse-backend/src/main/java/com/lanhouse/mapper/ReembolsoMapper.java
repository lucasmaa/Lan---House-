package com.lanhouse.mapper;

import com.lanhouse.dto.response.ReembolsoResponseDTO;
import com.lanhouse.model.entity.Reembolso;

public class ReembolsoMapper {

    private ReembolsoMapper(){

    }

    public static ReembolsoResponseDTO toResponseDTO(Reembolso reembolso){
        return ReembolsoResponseDTO.builder()
                .id(reembolso.getId())
                .usuarioNome(reembolso.getUsuario().getNome())
                .valor(reembolso.getValor())
                .motivo(reembolso.getMotivo())
                .dataHora(reembolso.getDataHora())
                .recargaOriginalId(reembolso.getRecargaOriginal() != null ? reembolso.getRecargaOriginal().getId() : null)
                .build();
    }

}
