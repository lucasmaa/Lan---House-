package com.lanhouse.dto.request;

import com.lanhouse.model.enums.TipoUsuario;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioRequestDTO {

    @NotBlank
    private String nome;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Pattern(regexp = "^\\d{4}$", message = "pin deve ter exatamente 4 dígitos numéricos")
    private String pin;

    @NotNull
    @Past
    private LocalDate dataNascimento;

    private TipoUsuario tipoUsuario;

}
