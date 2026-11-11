package com.lanhouse.controller;

import com.lanhouse.dto.request.RecargaRequestDTO;
import com.lanhouse.dto.response.RecargaResponseDTO;
import com.lanhouse.service.RecargaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recargas")
@RequiredArgsConstructor
public class RecargaController {

    private final RecargaService recargaService;

    @PostMapping
    public RecargaResponseDTO criar(@RequestBody @Valid RecargaRequestDTO dto){
        return recargaService.criar(dto);
    }

    @GetMapping
    public List<RecargaResponseDTO> listarTodos(){
        return recargaService.listarTodos();
    }

}