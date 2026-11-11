package com.lanhouse.model.entity;

import com.lanhouse.model.enums.CategoriaPC;
import com.lanhouse.model.enums.StatusPC;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pc")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PC {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nome;

    @Column(nullable = false)
    private String ip;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatusPC status = StatusPC.OFFLINE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private CategoriaPC categoria;


}
