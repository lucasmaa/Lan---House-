package com.lanhouse.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Trata tentativas de acesso a endpoints protegidos sem sessão autenticada,
 * devolvendo o mesmo formato de erro JSON usado pelo GlobalExceptionHandler.
 */
@Component
public class AuthEntryPointCustomizado implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                          AuthenticationException authException) throws IOException, ServletException {
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        String corpo = String.format(
                "{\"status\":401,\"mensagem\":\"Não autenticado\",\"timestamp\":\"%s\"}",
                LocalDateTime.now()
        );
        response.getWriter().write(corpo);
    }
}