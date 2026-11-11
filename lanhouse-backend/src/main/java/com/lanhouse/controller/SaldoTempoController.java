package com.lanhouse.controller;

import com.lanhouse.dto.response.SaldoTempoResponseDTO;
import com.lanhouse.model.entity.Usuario;
import com.lanhouse.service.PacoteService;
import com.lanhouse.service.impl.UsuarioAutenticadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/saldo-tempo")
@RequiredArgsConstructor
public class SaldoTempoController {

    private final PacoteService pacoteService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    @GetMapping("/mim")
    public List<SaldoTempoResponseDTO> meuSaldo(){
        Usuario usuario = usuarioAutenticadoService.obterUsuarioLogado();
        return pacoteService.listarSaldoPorUsuario(usuario.getId());
    }

    @GetMapping("/usuario/{id}")
    public List<SaldoTempoResponseDTO> saldoPorUsuario(@PathVariable Long id){
        return pacoteService.listarSaldoPorUsuario(id);
    }

}
