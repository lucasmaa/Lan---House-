package com.lanhouse.service;

import com.lanhouse.dto.request.OperadorRequestDTO;
import com.lanhouse.dto.response.OperadorResponseDTO;

public interface OperadorService {

    OperadorResponseDTO cadastrar(OperadorRequestDTO dto);

    /**
     * Confere se e-mail + senha pertencem a um operador com perfil GERENTE.
     * Lança EstadoInvalidoException com mensagem genérica se qualquer parte falhar.
     */
    void validarCredenciaisGerente(String email, String senha);

}
