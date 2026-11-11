package com.lanhouse.service;

import com.lanhouse.dto.request.PacoteRequestDTO;
import com.lanhouse.dto.response.PacoteResponseDTO;
import com.lanhouse.dto.response.SaldoTempoResponseDTO;
import com.lanhouse.model.enums.CategoriaPC;

import java.util.List;

public interface PacoteService {

    List<PacoteResponseDTO> listarPorCategoria(CategoriaPC categoria);
    List<PacoteResponseDTO> listarCorujaoPorCategoria(CategoriaPC categoria);

    SaldoTempoResponseDTO comprar (PacoteRequestDTO dto);

    List<SaldoTempoResponseDTO> listarSaldoPorUsuario(Long usuarioId);














}
