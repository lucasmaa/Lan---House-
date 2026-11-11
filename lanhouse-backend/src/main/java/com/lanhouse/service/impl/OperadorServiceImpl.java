package com.lanhouse.service.impl;

import com.lanhouse.dto.request.OperadorRequestDTO;
import com.lanhouse.dto.response.OperadorResponseDTO;
import com.lanhouse.exception.EstadoInvalidoException;
import com.lanhouse.mapper.OperadorMapper;
import com.lanhouse.model.entity.Operador;
import com.lanhouse.model.enums.PerfilOperador;
import com.lanhouse.repository.OperadorRepository;
import com.lanhouse.service.OperadorService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OperadorServiceImpl implements OperadorService {

    private final OperadorRepository operadorRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public OperadorResponseDTO cadastrar(OperadorRequestDTO dto) {
        validarCredenciaisGerente(dto.getGerenteEmail(), dto.getGerenteSenha());

        if (operadorRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new EstadoInvalidoException("Email já cadastrado: " + dto.getEmail());
        }
        Operador operador = Operador.builder()
                .nome(dto.getNome())
                .email(dto.getEmail())
                .senha(passwordEncoder.encode(dto.getSenha()))
                .perfil(dto.getPerfil())
                .build();
        return OperadorMapper.toResponseDTO(operadorRepository.save(operador));
    }

    @Override
    @Transactional(readOnly = true)
    public void validarCredenciaisGerente(String email, String senha) {
        // Mesma mensagem para e-mail inexistente, senha errada ou perfil CAIXA,
        // para não revelar qual das três partes falhou.
        boolean autorizado = email != null && senha != null
                && operadorRepository.findByEmail(email)
                        .filter(gerente -> passwordEncoder.matches(senha, gerente.getSenha()))
                        .filter(gerente -> gerente.getPerfil() == PerfilOperador.GERENTE)
                        .isPresent();

        if (!autorizado) {
            throw new EstadoInvalidoException("Credenciais de gerente inválidas");
        }
    }

}
