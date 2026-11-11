package com.lanhouse.dto.request;

import com.lanhouse.model.enums.PerfilOperador;
import jakarta.validation.constraints.*;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperadorRequestDTO {

    @NotBlank
    private String nome;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String senha;

    @NotNull
    private PerfilOperador perfil;

    // Credenciais do GERENTE que autoriza este cadastro (conferidas no serviço).
    @NotBlank
    private String gerenteEmail;

    @NotBlank
    private String gerenteSenha;

}
