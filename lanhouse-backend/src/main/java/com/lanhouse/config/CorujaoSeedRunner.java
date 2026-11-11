package com.lanhouse.config;

import com.lanhouse.model.entity.Pacote;
import com.lanhouse.model.enums.CategoriaPC;
import com.lanhouse.repository.PacoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Garante um pacote corujão por categoria (MESTRE e DIAMANTE).
 *
 * Preço e duração ainda não foram definidos: as linhas nascem com 0/0 só para
 * existirem no banco. Quando os valores reais forem decididos, basta um UPDATE, ex.:
 *   UPDATE pacote SET preco = 25.00, duracao = 480 WHERE corujao AND categoria = 'MESTRE';
 *
 * Idempotente: só cria a linha se ainda não houver corujão naquela categoria, então
 * reiniciar o servidor não duplica nem sobrescreve valores já ajustados no banco.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CorujaoSeedRunner implements ApplicationRunner {

    private final PacoteRepository pacoteRepository;

    @Override
    public void run(ApplicationArguments args) {
        for (CategoriaPC categoria : List.of(CategoriaPC.MESTRE, CategoriaPC.DIAMANTE)) {
            if (pacoteRepository.existsByCategoriaAndCorujaoTrue(categoria)) {
                continue;
            }
            pacoteRepository.save(Pacote.builder()
                    .categoria(categoria)
                    .corujao(true)
                    .preco(BigDecimal.ZERO)
                    .duracao(0)
                    .build());
            log.warn("Pacote corujão {} criado com preço e duração PROVISÓRIOS (0) — atualize quando definir os valores.", categoria);
        }
    }
}
