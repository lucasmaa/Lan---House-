package com.lanhouse.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessaoResponseDTO {

    private Long id;
    private String pcNome;
    private Long usuarioId;
    private String usuarioNome;
    private LocalDateTime inicio;
    private LocalDateTime fim;
    private Integer duracaoMinutos;
    private BigDecimal valorTotal;
    private Boolean ativa;
    private Boolean maiorDeIdade;
}
