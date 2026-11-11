package com.lanhouse.controller;

import com.lanhouse.dto.request.OperadorRequestDTO;
import com.lanhouse.dto.response.OperadorResponseDTO;
import com.lanhouse.service.OperadorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

// Exige operador logado (/api/** pede ROLE_ADM no SecurityConfig) e, no corpo,
// credenciais de um GERENTE (gerenteEmail/gerenteSenha), conferidas no OperadorService.
@RestController
@RequestMapping("/api/operadores")
@RequiredArgsConstructor
public class OperadorController {

    private final OperadorService operadorService;

    @PostMapping
    public OperadorResponseDTO cadastrar(@RequestBody @Valid OperadorRequestDTO dto) {
        return operadorService.cadastrar(dto);
    }

}
