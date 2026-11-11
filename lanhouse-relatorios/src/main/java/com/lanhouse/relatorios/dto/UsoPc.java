package com.lanhouse.relatorios.dto;

public record UsoPc(
        Long pcId,
        String nome,
        String categoria,
        String status,
        int quantidadeSessoes,
        long minutosUsados,
        boolean emUsoAgora
) {
}
