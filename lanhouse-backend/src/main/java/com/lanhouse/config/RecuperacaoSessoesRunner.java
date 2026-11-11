package com.lanhouse.config;

import com.lanhouse.service.SessaoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * RNF05: se o servidor cair com sessões ainda "ativa=true" no banco, ao subir de novo
 * encerra essas sessões automaticamente e devolve o tempo não usado ao SaldoTempo.
 * Não mexe no status do PC — ele volta pra LIVRE sozinho quando o agente WebSocket reconectar.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RecuperacaoSessoesRunner implements ApplicationRunner {

    private final SessaoService sessaoService;

    @Override
    public void run(ApplicationArguments args) {
        int quantidade = sessaoService.recuperarSessoesAtivas();
        if (quantidade > 0) {
            log.info("Sessões recuperadas após reinício do servidor: {}", quantidade);
        }
    }
}