package com.lanhouse.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrocaSenhaRequestDTO {

    @NotBlank
    private String senhaAtual;

    @NotBlank
    @Size(min = 8, message = "a nova senha precisa ter pelo menos 8 caracteres")
    private String senhaNova;

}
