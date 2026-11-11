package com.lanhouse.dto.response;

import com.lanhouse.model.enums.StatusUsuario;
import com.lanhouse.model.enums.TipoUsuario;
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
public class UsuarioResponseDTO {

    private Long id;
    private String nome;
    private String email;
    private BigDecimal saldo;
    private TipoUsuario tipoUsuario;
    private LocalDateTime dataCadastro;
    private StatusUsuario statusUsuario;
}
