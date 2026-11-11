package com.lanhouse.controller;

import com.lanhouse.dto.request.UsuarioAtualizacaoDTO;
import com.lanhouse.dto.request.UsuarioRequestDTO;
import com.lanhouse.dto.response.UsuarioResponseDTO;
import com.lanhouse.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public List<UsuarioResponseDTO> listarTodos(){
        return usuarioService.listarTodos();
    }

    @GetMapping("/{id}")
    public UsuarioResponseDTO buscarPorId(@PathVariable Long id){
        return usuarioService.buscarPorId(id);
    }

    @GetMapping("/buscar")
    public List<UsuarioResponseDTO> buscarPorNome(@RequestParam String nome) {
        return usuarioService.buscarPorNome(nome);
    }

    @PostMapping
    public UsuarioResponseDTO cadastrar(@RequestBody @Valid UsuarioRequestDTO dto){
        return usuarioService.cadastrar(dto);
    }

    @PutMapping("/{id}")
    public UsuarioResponseDTO atualizar(@PathVariable Long id, @RequestBody @Valid UsuarioAtualizacaoDTO dto) {
        return usuarioService.atualizar(id, dto);
    }


}