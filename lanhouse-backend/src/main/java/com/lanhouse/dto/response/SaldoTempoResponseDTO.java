package com.lanhouse.dto.response;

import com.lanhouse.model.enums.CategoriaPC;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaldoTempoResponseDTO {

    private Long id;
    private CategoriaPC categoria;
    private Integer minutosDisponiveis;
    private String usuarioNome;

}
