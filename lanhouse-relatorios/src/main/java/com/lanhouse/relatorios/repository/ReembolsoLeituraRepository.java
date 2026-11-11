package com.lanhouse.relatorios.repository;

import com.lanhouse.relatorios.model.ReembolsoLeitura;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface ReembolsoLeituraRepository extends Repository<ReembolsoLeitura, Long> {

    @Query("select coalesce(sum(r.valor), 0) from ReembolsoLeitura r where r.dataHora >= :de and r.dataHora < :ate")
    BigDecimal somarNoPeriodo(@Param("de") LocalDateTime de, @Param("ate") LocalDateTime ate);

    long countByDataHoraGreaterThanEqualAndDataHoraLessThan(LocalDateTime de, LocalDateTime ate);
}
