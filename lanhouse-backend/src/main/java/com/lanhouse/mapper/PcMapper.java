package com.lanhouse.mapper;

import com.lanhouse.dto.response.PcResponseDTO;
import com.lanhouse.model.entity.PC;

public class PcMapper {

    private PcMapper() {
    }

    public static PcResponseDTO toResponseDTO(PC pc) {
        return PcResponseDTO.builder()
                .id(pc.getId())
                .nome(pc.getNome())
                .ip(pc.getIp())
                .status(pc.getStatus())
                .categoria(pc.getCategoria())
                .build();
    }
}
