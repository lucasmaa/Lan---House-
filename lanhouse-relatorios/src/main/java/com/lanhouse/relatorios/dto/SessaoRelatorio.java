package com.lanhouse.relatorios.dto;

import java.math.BigDecimal;

public record SessaoRelatorio(
        Long id,
        String pcNome,
        Long usuarioId,
        String usuarioNome,
        String inicio,
        String fim,
        Integer duracaoMinutos,
        BigDecimal valorTotal,
        Boolean ativa
) {
}
