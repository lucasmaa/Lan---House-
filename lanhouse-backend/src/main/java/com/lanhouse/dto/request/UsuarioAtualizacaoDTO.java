package com.lanhouse.dto.request;

import com.lanhouse.model.enums.TipoUsuario;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Dados editáveis de um usuário já cadastrado. PIN e data de nascimento ficam
 * de fora de propósito (alteração mais sensível; dá pra expandir depois).
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioAtualizacaoDTO {

    @NotBlank
    private String nome;

    @NotBlank
    @Email
    private String email;

    @NotNull
    private TipoUsuario tipoUsuario;

}
