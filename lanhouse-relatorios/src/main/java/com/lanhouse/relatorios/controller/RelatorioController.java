package com.lanhouse.relatorios.controller;

import com.lanhouse.relatorios.dto.ReceitaDoDia;
import com.lanhouse.relatorios.dto.SessaoRelatorio;
import com.lanhouse.relatorios.dto.UsoPc;
import com.lanhouse.relatorios.service.RelatorioService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

/** Resolvers das queries de src/main/resources/graphql/schema.graphqls. */
@Controller
@RequiredArgsConstructor
public class RelatorioController {

    private final RelatorioService relatorioService;

    @QueryMapping
    public List<SessaoRelatorio> historicoSessoes(@Argument Long usuarioId,
                                                  @Argument String dataInicio,
                                                  @Argument String dataFim,
                                                  @Argument Integer limite) {
        return relatorioService.historicoSessoes(usuarioId, dataInicio, dataFim, limite);
    }

    @QueryMapping
    public ReceitaDoDia receitaDoDia(@Argument String data) {
        return relatorioService.receitaDoDia(data);
    }

    @QueryMapping
    public List<UsoPc> usoDePcs(@Argument String data) {
        return relatorioService.usoDePcs(data);
    }
}
