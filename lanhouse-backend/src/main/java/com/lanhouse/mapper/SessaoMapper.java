package com.lanhouse.mapper;

import com.lanhouse.dto.response.SessaoResponseDTO;
import com.lanhouse.model.entity.Sessao;

import java.time.LocalDate;
import java.time.Period;

public class SessaoMapper {

    private SessaoMapper(){

    }

    public static SessaoResponseDTO toResponseDTO(Sessao sessao){
        return SessaoResponseDTO.builder()
                .id(sessao.getId())
                .inicio(sessao.getInicio())
                .fim(sessao.getFim())
                .valorTotal(sessao.getValorTotal())
                .duracaoMinutos(sessao.getDuracaoMinutos())
                .ativa(sessao.getAtiva())
                .pcNome(sessao.getPc().getNome())
                .usuarioId(sessao.getUsuario().getId())
                .usuarioNome(sessao.getUsuario().getNome())
                .maiorDeIdade(Period.between(sessao.getUsuario().getDataNascimento(), LocalDate.now()).getYears() >= 18)
                .build();
    }

}
