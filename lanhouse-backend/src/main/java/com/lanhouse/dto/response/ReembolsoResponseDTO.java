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
public class ReembolsoResponseDTO {

    private Long id;
    private String usuarioNome;
    private BigDecimal valor;
    private String motivo;
    private LocalDateTime dataHora;
    private Long recargaOriginalId;

}
