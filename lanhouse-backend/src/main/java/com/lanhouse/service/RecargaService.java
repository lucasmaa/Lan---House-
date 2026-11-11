package com.lanhouse.service;

import com.lanhouse.dto.request.RecargaRequestDTO;
import com.lanhouse.dto.response.RecargaResponseDTO;

import java.util.List;

public interface RecargaService {

    RecargaResponseDTO criar(RecargaRequestDTO dto);

    List<RecargaResponseDTO> listarTodos();

}