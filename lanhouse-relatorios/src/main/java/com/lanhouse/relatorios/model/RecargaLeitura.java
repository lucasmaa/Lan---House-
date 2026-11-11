package com.lanhouse.relatorios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Visão somente-leitura da tabela "recarga" do Serviço Núcleo. */
@Entity
@Immutable
@Table(name = "recarga")
@Getter
public class RecargaLeitura {

    @Id
    private Long id;

    @Column
    private BigDecimal valor;

    @Column
    private LocalDateTime dataHora;
}
