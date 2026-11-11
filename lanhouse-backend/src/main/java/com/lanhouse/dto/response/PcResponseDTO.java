package com.lanhouse.dto.response;

import com.lanhouse.model.enums.CategoriaPC;
import com.lanhouse.model.enums.StatusPC;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * O que a API devolve para o painel do operador (RF04).
 * Separado da entidade PC para não acoplar o contrato da API ao schema do banco.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PcResponseDTO {

    private Long id;
    private String nome;
    private String ip;
    private StatusPC status;
    private CategoriaPC categoria;
}
