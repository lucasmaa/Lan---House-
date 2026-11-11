package com.lanhouse.dto.response;

import com.lanhouse.model.enums.CategoriaPC;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PacoteResponseDTO {

    private Long id;
    private CategoriaPC categoria;
    private BigDecimal preco;
    private Integer duracao;
    private Boolean corujao;

}
