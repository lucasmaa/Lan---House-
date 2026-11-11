package com.lanhouse.controller;

import com.lanhouse.dto.response.PcResponseDTO;
import com.lanhouse.service.PcService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST usados pelo painel do operador (RF04).
 * O cadastro em si dos PCs acontece via WebSocket quando o agente conecta (RF01) -
 * aqui é só leitura.
 */
@RestController
@RequestMapping("/api/pcs")
@RequiredArgsConstructor
public class PcController {

    private final PcService pcService;

    @GetMapping
    public List<PcResponseDTO> listarTodos() {
        return pcService.listarTodos();
    }

    @GetMapping("/{id}/status")
    public PcResponseDTO buscarPorId(@PathVariable Long id) {
        return pcService.buscarPorId(id);
    }
}
