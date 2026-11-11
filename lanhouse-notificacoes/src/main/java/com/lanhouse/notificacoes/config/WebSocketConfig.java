package com.lanhouse.notificacoes.config;

import com.lanhouse.notificacoes.websocket.PcStatusWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final PcStatusWebSocketHandler pcStatusWebSocketHandler;

    @Value("${lanhouse.notificacoes.origens-permitidas}")
    private String[] origensPermitidas;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // Painel do operador conecta em ws://localhost:8083/ws/status-pcs
        registry.addHandler(pcStatusWebSocketHandler, "/ws/status-pcs")
                .setAllowedOrigins(origensPermitidas);
    }
}
