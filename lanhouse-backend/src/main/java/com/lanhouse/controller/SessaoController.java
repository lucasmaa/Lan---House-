package com.lanhouse.controller;

import com.lanhouse.dto.request.SessaoRequestDTO;
import com.lanhouse.dto.response.SessaoResponseDTO;
import com.lanhouse.model.entity.Usuario;
import com.lanhouse.service.SessaoService;
import com.lanhouse.service.impl.UsuarioAutenticadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessoes")
@RequiredArgsConstructor
public class SessaoController {

    private final SessaoService sessaoService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;


    @GetMapping("/ativas")
    public List<SessaoResponseDTO> listarAtividades(){
        return sessaoService.listarAtivas();
    }

    @GetMapping("/historico")
    public List<SessaoResponseDTO> listarHistorico(){
        return sessaoService.listarHistorico();
    }

    @GetMapping("/historico/usuario/{id}")
    public List<SessaoResponseDTO> buscarPorId(@PathVariable Long id){
        return sessaoService.buscarHistoricoPorUsuario(id);

    }

    @GetMapping("/minha-ativa")
    public SessaoResponseDTO minhaAtiva(){
        Usuario usuario = usuarioAutenticadoService.obterUsuarioLogado();
        return sessaoService.buscarSessaoAtivaPorUsuario(usuario.getId());
    }

    @PostMapping("/abrir")
    public SessaoResponseDTO abrir(@RequestBody @Valid SessaoRequestDTO dto) {
        return sessaoService.abrirSessao(dto);
    }

    @PostMapping("/encerrar/{id}")
    public SessaoResponseDTO encerrar(@PathVariable Long id) {
        return sessaoService.encerrarManualmente(id);
    }

}
