package com.lanhouse.model.entity;

import com.lanhouse.model.enums.CategoriaPC;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;

@Entity
@Table(name = "pacote")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pacote {

    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer duracao;

    @Column(nullable = false)
    private BigDecimal preco;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CategoriaPC categoria;

    /**
     * Diferencia o pacote corujão de um pacote normal. O DEFAULT false no banco
     * permite que o ddl-auto adicione a coluna sem quebrar as linhas que já existem.
     */
    @Builder.Default
    @ColumnDefault("false")
    @Column(nullable = false)
    private Boolean corujao = false;

}
