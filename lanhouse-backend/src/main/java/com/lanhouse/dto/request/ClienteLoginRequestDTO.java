package com.lanhouse.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClienteLoginRequestDTO {

    @NotBlank
    private String email;

    @NotBlank
    private String pin;

}