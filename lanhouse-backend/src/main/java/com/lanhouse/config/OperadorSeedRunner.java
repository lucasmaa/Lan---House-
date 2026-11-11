package com.lanhouse.config;

import com.lanhouse.model.entity.Operador;
import com.lanhouse.model.enums.PerfilOperador;
import com.lanhouse.repository.OperadorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Garante que sempre exista pelo menos um operador para o primeiro login,
 * já que não há endpoint público de cadastro de operador.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OperadorSeedRunner implements ApplicationRunner {

    private final OperadorRepository operadorRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (operadorRepository.count() == 0) {
            Operador operador = Operador.builder()
                    .nome("Administrador")
                    .email("admin@lanhouse.com")
                    .senha(passwordEncoder.encode("AlterarSenha123"))
                    .perfil(PerfilOperador.GERENTE)
                    .build();
            operadorRepository.save(operador);
            log.warn("Operador padrão criado (admin@lanhouse.com) — TROQUE ESSA SENHA antes de usar em produção de verdade.");
        }
    }
}