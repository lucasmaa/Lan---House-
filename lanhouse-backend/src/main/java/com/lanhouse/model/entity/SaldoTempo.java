package com.lanhouse.model.entity;

import com.lanhouse.model.enums.CategoriaPC;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "saldotempo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaldoTempo {

    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer minutosDisponiveis;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CategoriaPC categoria;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;




}
