package com.lanhouse.websocket;

import com.lanhouse.model.enums.StatusPC;
import com.lanhouse.service.PcService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gerencia as conexões WebSocket dos agentes instalados em cada PC (RF14).
 * Mapeia nome do PC -> sessão WebSocket ativa, e expõe os métodos que o
 * SessaoService vai usar para mandar UNLOCK/LOCK (RF15, RF16).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PcWebSocketHandler extends TextWebSocketHandler {

    private final PcService pcService;

    // nome do PC -> sessão WebSocket ativa
    private final Map<String, WebSocketSession> sessoesPorPc = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String nome = extrairNomeDaQuery(session);
        String ip = extrairIp(session);

        sessoesPorPc.put(nome, session);
        pcService.registrarOuAtualizar(nome, ip, StatusPC.LIVRE);

        log.info("Agente conectado: {} ({})", nome, ip);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String nome = extrairNomeDaQuery(session);

        sessoesPorPc.remove(nome);
        pcService.atualizarStatus(nome, StatusPC.OFFLINE);

        log.info("Agente desconectado: {} ({})", nome, status);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // Reservado para HEARTBEAT (opcional, seção 5.3 do doc de requisitos).
        log.debug("Mensagem recebida de {}: {}", extrairNomeDaQuery(session), message.getPayload());
    }

    /**
     * Envia comando de desbloqueio para o agente de um PC específico (RF15).
     * Chamado pelo SessaoService ao abrir uma sessão.
     */
    public void enviarUnlock(String nomePc, int minutos) {
        enviarComando(nomePc, "UNLOCK:" + minutos);
    }

    /**
     * Envia comando de bloqueio para o agente de um PC específico (RF16).
     * Chamado pelo SessaoService ao encerrar uma sessão (manual ou automática).
     */
    public void enviarLock(String nomePc) {
        enviarComando(nomePc, "LOCK");
    }

    public boolean estaConectado(String nomePc) {
        WebSocketSession session = sessoesPorPc.get(nomePc);
        return session != null && session.isOpen();
    }

    private void enviarComando(String nomePc, String comando) {
        WebSocketSession session = sessoesPorPc.get(nomePc);
        if (session == null || !session.isOpen()) {
            log.warn("Não foi possível enviar '{}' para {}: agente não conectado", comando, nomePc);
            return;
        }
        try {
            session.sendMessage(new TextMessage(comando));
        } catch (IOException e) {
            log.error("Falha ao enviar comando '{}' para {}", comando, nomePc, e);
        }
    }

    private String extrairNomeDaQuery(WebSocketSession session) {
        // Conexão esperada: ws://host:8080/ws/pc?nome=PC-01 (seção 5.3 do doc de requisitos)
        Map<String, String> params = UriComponentsBuilder.fromUri(session.getUri())
                .build()
                .getQueryParams()
                .toSingleValueMap();
        String nome = params.get("nome");
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Conexão WebSocket sem parâmetro 'nome' na query string");
        }
        return nome;
    }

    private String extrairIp(WebSocketSession session) {
        return session.getRemoteAddress() != null
                ? session.getRemoteAddress().getAddress().getHostAddress()
                : "desconhecido";
    }
}
