package com.lanhouse.model.entity;

import com.lanhouse.model.enums.PerfilOperador;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "operador")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Operador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String senha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PerfilOperador perfil;

}