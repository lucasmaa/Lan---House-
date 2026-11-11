package com.lanhouse.notificacoes.repository;

import com.lanhouse.notificacoes.dto.PcStatusDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Lê o status dos PCs da mesma tabela que o Serviço Núcleo mantém. Somente SELECT. */
@Repository
@RequiredArgsConstructor
public class PcStatusRepository {

    private final JdbcTemplate jdbcTemplate;

    public List<PcStatusDTO> listarTodos() {
        return jdbcTemplate.query(
                "SELECT id, nome, status, categoria FROM pc ORDER BY nome",
                (rs, linha) -> new PcStatusDTO(
                        rs.getLong("id"),
                        rs.getString("nome"),
                        rs.getString("status"),
                        rs.getString("categoria")));
    }
}
