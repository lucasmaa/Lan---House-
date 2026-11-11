package com.lanhouse.notificacoes.websocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lanhouse.notificacoes.dto.PcStatusDTO;
import com.lanhouse.notificacoes.repository.PcStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Transmite o status dos PCs para o painel do operador.
 *
 * Quem grava o status continua sendo o Serviço Núcleo (agentes em /ws/pc e sessões).
 * Aqui só relemos a tabela pc periodicamente e, quando algo muda, mandamos a lista
 * completa para todos os painéis conectados. Ao conectar, o painel já recebe a lista atual.
 *
 * Mensagem: {"tipo":"STATUS_PCS","pcs":[{"id":1,"nome":"PC-01","status":"LIVRE","categoria":"DIAMANTE"}]}
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PcStatusWebSocketHandler extends TextWebSocketHandler {

    private static final int LIMITE_ENVIO_MS = 5_000;
    private static final int LIMITE_BUFFER_BYTES = 512 * 1024;

    private final PcStatusRepository pcStatusRepository;
    private final ObjectMapper objectMapper;

    // id da sessão WebSocket -> sessão decorada (permite envio a partir de threads diferentes)
    private final Map<String, WebSocketSession> paineis = new ConcurrentHashMap<>();

    private volatile String ultimaMensagem;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        WebSocketSession painel = new ConcurrentWebSocketSessionDecorator(session, LIMITE_ENVIO_MS, LIMITE_BUFFER_BYTES);
        paineis.put(session.getId(), painel);
        log.info("Painel conectado: {} ({} conectado(s))", session.getId(), paineis.size());

        String mensagem = ultimaMensagem != null ? ultimaMensagem : lerMensagemAtual();
        if (mensagem != null) {
            enviar(painel, mensagem);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        paineis.remove(session.getId());
        log.info("Painel desconectado: {} ({})", session.getId(), status);
    }

    @Scheduled(fixedDelayString = "${lanhouse.notificacoes.intervalo-ms}")
    public void verificarMudancas() {
        String mensagem = lerMensagemAtual();
        if (mensagem == null || mensagem.equals(ultimaMensagem)) {
            return;
        }
        ultimaMensagem = mensagem;
        paineis.values().forEach(painel -> enviar(painel, mensagem));
    }

    private String lerMensagemAtual() {
        try {
            List<PcStatusDTO> pcs = pcStatusRepository.listarTodos();
            return objectMapper.writeValueAsString(Map.of("tipo", "STATUS_PCS", "pcs", pcs));
        } catch (JsonProcessingException e) {
            log.error("Falha ao serializar status dos PCs", e);
            return null;
        } catch (RuntimeException e) {
            log.warn("Falha ao ler status dos PCs do banco: {}", e.getMessage());
            return null;
        }
    }

    private void enviar(WebSocketSession painel, String mensagem) {
        if (!painel.isOpen()) {
            paineis.remove(painel.getId());
            return;
        }
        try {
            painel.sendMessage(new TextMessage(mensagem));
        } catch (IOException | IllegalStateException e) {
            log.warn("Falha ao enviar status para o painel {}: {}", painel.getId(), e.getMessage());
        }
    }
}
