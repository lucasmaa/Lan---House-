package com.lanhouse.controller;

import com.lanhouse.dto.request.PacoteCompraProprioDTO;
import com.lanhouse.dto.request.PacoteRequestDTO;
import com.lanhouse.dto.response.PacoteResponseDTO;
import com.lanhouse.dto.response.SaldoTempoResponseDTO;
import com.lanhouse.model.entity.Usuario;
import com.lanhouse.model.enums.CategoriaPC;
import com.lanhouse.service.PacoteService;
import com.lanhouse.service.impl.UsuarioAutenticadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pacotes")
@RequiredArgsConstructor
public class PacoteController {

    private final PacoteService pacoteService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    @GetMapping("/corujao/{categoria}")
    public List<PacoteResponseDTO> listarCorujao(@PathVariable CategoriaPC categoria){
        return pacoteService.listarCorujaoPorCategoria(categoria);
    }

    @GetMapping("/{categoria}")
    public List<PacoteResponseDTO> listarCategorias(@PathVariable CategoriaPC categoria){
        return pacoteService.listarPorCategoria(categoria);
    }

    @PostMapping
    public SaldoTempoResponseDTO pacote(@RequestBody @Valid PacoteRequestDTO dto){
        return pacoteService.comprar(dto);
    }

    @PostMapping("/mim")
    public SaldoTempoResponseDTO comprarParaMim(@RequestBody @Valid PacoteCompraProprioDTO dto){
        Usuario usuario = usuarioAutenticadoService.obterUsuarioLogado();
        PacoteRequestDTO pacoteRequestDTO = PacoteRequestDTO.builder()
                .usuarioId(usuario.getId())
                .pacoteId(dto.getPacoteId())
                .build();
        return pacoteService.comprar(pacoteRequestDTO);
    }

}
