package com.lanhouse.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PacoteCompraProprioDTO {

    @NotNull
    private Long pacoteId;

}