package com.lanhouse.model.entity;

import com.lanhouse.model.enums.StatusUsuario;
import com.lanhouse.model.enums.TipoUsuario;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String pin;

    @Column
    private LocalDate dataNascimento;

    @Column
    private  LocalDateTime dataCadastro;

    @Column
    @Builder.Default
    private BigDecimal saldo = BigDecimal.ZERO;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatusUsuario statusUsuario = StatusUsuario.ATIVO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TipoUsuario tipoUsuario = TipoUsuario.NORMAL;

}
