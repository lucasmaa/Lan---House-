package com.lanhouse.config;

import com.lanhouse.websocket.PcWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final PcWebSocketHandler pcWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // Endpoint que os agentes usam para conectar: ws://host:8080/ws/pc?nome=PC-01 (RF14, RF17)
        registry.addHandler(pcWebSocketHandler, "/ws/pc")
                .setAllowedOrigins("*"); // RNF09: em produção, restringir à rede local
    }
}
