package com.lanhouse.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sessao")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sessao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private LocalDateTime fim;

    @Column
    private BigDecimal valorTotal;

    @Column(nullable = false)
    private Integer duracaoMinutos;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativa = true;

    @ManyToOne
    @JoinColumn(name = "pc_id", nullable = false)
    private PC pc;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

}
