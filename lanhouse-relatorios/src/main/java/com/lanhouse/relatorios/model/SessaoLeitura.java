package com.lanhouse.relatorios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Visão somente-leitura da tabela "sessao" do Serviço Núcleo. */
@Entity
@Immutable
@Table(name = "sessao")
@Getter
public class SessaoLeitura {

    @Id
    private Long id;

    @Column
    private LocalDateTime inicio;

    @Column
    private LocalDateTime fim;

    @Column
    private Integer duracaoMinutos;

    @Column
    private BigDecimal valorTotal;

    @Column
    private Boolean ativa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pc_id")
    private PcLeitura pc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private UsuarioLeitura usuario;
}
