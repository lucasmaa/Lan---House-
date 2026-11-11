package com.lanhouse.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessaoRequestDTO {

    @NotNull
    private Long usuarioId;

    @NotNull
    private Long pcId;

}
