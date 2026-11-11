package com.lanhouse.relatorios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

/**
 * Visão somente-leitura da tabela "usuario" do Serviço Núcleo.
 * Mapeia só o necessário para relatórios (PIN e e-mail ficam de fora de propósito).
 */
@Entity
@Immutable
@Table(name = "usuario")
@Getter
public class UsuarioLeitura {

    @Id
    private Long id;

    @Column
    private String nome;
}
