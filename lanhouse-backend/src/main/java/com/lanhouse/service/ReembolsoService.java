package com.lanhouse.service;

import com.lanhouse.dto.request.ReembolsoRequestDTO;
import com.lanhouse.dto.response.ReembolsoResponseDTO;

import java.util.List;

public interface ReembolsoService {

    ReembolsoResponseDTO estornar(ReembolsoRequestDTO dto);

    List<ReembolsoResponseDTO> listarTodos();

}
