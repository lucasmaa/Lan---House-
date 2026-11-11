package com.lanhouse.controller;

import com.lanhouse.dto.request.ReembolsoRequestDTO;
import com.lanhouse.dto.response.ReembolsoResponseDTO;
import com.lanhouse.service.ReembolsoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reembolsos")
@RequiredArgsConstructor
public class ReembolsoController {

    private final ReembolsoService reembolsoService;

    @PostMapping
    public ReembolsoResponseDTO estornar(@RequestBody @Valid ReembolsoRequestDTO dto){
        return reembolsoService.estornar(dto);
    }

    @GetMapping
    public List<ReembolsoResponseDTO> listarTodos(){
        return reembolsoService.listarTodos();
    }

}
