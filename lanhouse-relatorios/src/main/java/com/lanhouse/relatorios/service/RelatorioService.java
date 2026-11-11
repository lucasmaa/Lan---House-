package com.lanhouse.relatorios.service;

import com.lanhouse.relatorios.dto.ReceitaDoDia;
import com.lanhouse.relatorios.dto.SessaoRelatorio;
import com.lanhouse.relatorios.dto.UsoPc;
import com.lanhouse.relatorios.model.PcLeitura;
import com.lanhouse.relatorios.model.SessaoLeitura;
import com.lanhouse.relatorios.repository.PcLeituraRepository;
import com.lanhouse.relatorios.repository.RecargaLeituraRepository;
import com.lanhouse.relatorios.repository.ReembolsoLeituraRepository;
import com.lanhouse.relatorios.repository.SessaoLeituraRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Consultas agregadas sobre as tabelas do Serviço Núcleo. Só faz SELECT:
 * toda escrita (sessões, recargas, reembolsos) continua sendo do núcleo.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RelatorioService {

    private static final int LIMITE_MAXIMO = 1000;
    private static final LocalDate SEM_LIMITE_INICIO = LocalDate.of(1970, 1, 1);
    private static final LocalDate SEM_LIMITE_FIM = LocalDate.of(9999, 12, 31);

    private final SessaoLeituraRepository sessaoRepository;
    private final PcLeituraRepository pcRepository;
    private final RecargaLeituraRepository recargaRepository;
    private final ReembolsoLeituraRepository reembolsoRepository;

    public List<SessaoRelatorio> historicoSessoes(Long usuarioId, String dataInicio, String dataFim, Integer limite) {
        LocalDateTime de = converterData(dataInicio, SEM_LIMITE_INICIO).atStartOfDay();
        // dataFim é inclusiva: vai até o começo do dia seguinte
        LocalDateTime ate = converterData(dataFim, SEM_LIMITE_FIM).plusDays(1).atStartOfDay();
        int tamanho = Math.clamp(limite == null ? 100 : limite, 1, LIMITE_MAXIMO);
        PageRequest pagina = PageRequest.of(0, tamanho);

        List<SessaoLeitura> sessoes = usuarioId == null
                ? sessaoRepository.buscarPorPeriodo(de, ate, pagina)
                : sessaoRepository.buscarPorUsuarioEPeriodo(usuarioId, de, ate, pagina);

        return sessoes.stream()
                .map(s -> new SessaoRelatorio(
                        s.getId(),
                        s.getPc().getNome(),
                        s.getUsuario().getId(),
                        s.getUsuario().getNome(),
                        s.getInicio().toString(),
                        s.getFim() != null ? s.getFim().toString() : null,
                        s.getDuracaoMinutos(),
                        s.getValorTotal(),
                        s.getAtiva()))
                .toList();
    }

    // RF32: receita do dia = soma das recargas menos soma dos reembolsos.
    public ReceitaDoDia receitaDoDia(String data) {
        LocalDate dia = converterData(data, LocalDate.now());
        LocalDateTime de = dia.atStartOfDay();
        LocalDateTime ate = dia.plusDays(1).atStartOfDay();

        BigDecimal totalRecargas = recargaRepository.somarNoPeriodo(de, ate);
        BigDecimal totalReembolsos = reembolsoRepository.somarNoPeriodo(de, ate);

        return new ReceitaDoDia(
                dia.toString(),
                totalRecargas,
                recargaRepository.countByDataHoraGreaterThanEqualAndDataHoraLessThan(de, ate),
                totalReembolsos,
                reembolsoRepository.countByDataHoraGreaterThanEqualAndDataHoraLessThan(de, ate),
                totalRecargas.subtract(totalReembolsos));
    }

    public List<UsoPc> usoDePcs(String data) {
        LocalDate dia = converterData(data, LocalDate.now());
        LocalDateTime de = dia.atStartOfDay();
        LocalDateTime ate = dia.plusDays(1).atStartOfDay();
        LocalDateTime agora = LocalDateTime.now();

        Map<Long, List<SessaoLeitura>> sessoesPorPc = sessaoRepository.buscarQueTocaramPeriodo(de, ate).stream()
                .collect(Collectors.groupingBy(s -> s.getPc().getId()));

        return pcRepository.findAllByOrderByNomeAsc().stream()
                .map(pc -> montarUso(pc, sessoesPorPc.getOrDefault(pc.getId(), List.of()), de, ate, agora))
                .toList();
    }

    private UsoPc montarUso(PcLeitura pc, List<SessaoLeitura> sessoes,
                            LocalDateTime de, LocalDateTime ate, LocalDateTime agora) {
        long minutos = 0;
        for (SessaoLeitura sessao : sessoes) {
            // Conta só o pedaço da sessão que cai dentro do dia (e nunca além de agora).
            LocalDateTime inicio = sessao.getInicio().isBefore(de) ? de : sessao.getInicio();
            LocalDateTime fim = sessao.getFim() != null ? sessao.getFim() : agora;
            if (fim.isAfter(ate)) fim = ate;
            if (fim.isAfter(agora)) fim = agora;
            if (fim.isAfter(inicio)) {
                minutos += Duration.between(inicio, fim).toMinutes();
            }
        }

        boolean emUsoAgora = sessoes.stream().anyMatch(s -> Boolean.TRUE.equals(s.getAtiva()));

        return new UsoPc(pc.getId(), pc.getNome(), pc.getCategoria(), pc.getStatus(),
                sessoes.size(), minutos, emUsoAgora);
    }

    private LocalDate converterData(String valor, LocalDate padrao) {
        if (valor == null || valor.isBlank()) {
            return padrao;
        }
        try {
            return LocalDate.parse(valor.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida: '" + valor + "' (use o formato AAAA-MM-DD)");
        }
    }
}
