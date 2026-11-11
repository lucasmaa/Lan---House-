package com.lanhouse.relatorios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

/**
 * Visão somente-leitura da tabela "pc" do Serviço Núcleo.
 * Status e categoria ficam como texto para não duplicar os enums do núcleo.
 */
@Entity
@Immutable
@Table(name = "pc")
@Getter
public class PcLeitura {

    @Id
    private Long id;

    @Column
    private String nome;

    @Column
    private String status;

    @Column
    private String categoria;
}
