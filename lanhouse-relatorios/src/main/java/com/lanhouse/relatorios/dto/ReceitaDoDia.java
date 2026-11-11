package com.lanhouse.relatorios.dto;

import java.math.BigDecimal;

public record ReceitaDoDia(
        String data,
        BigDecimal totalRecargas,
        long quantidadeRecargas,
        BigDecimal totalReembolsos,
        long quantidadeReembolsos,
        BigDecimal receitaLiquida
) {
}
