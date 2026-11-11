package com.lanhouse.repository;

import com.lanhouse.model.entity.Pacote;
import com.lanhouse.model.enums.CategoriaPC;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PacoteRepository extends JpaRepository<Pacote, Long> {

    List<Pacote> findByCategoria(CategoriaPC categoria);

    // corujao = false -> pacotes normais; corujao = true -> pacotes corujão.
    List<Pacote> findByCategoriaAndCorujao(CategoriaPC categoria, Boolean corujao);

    boolean existsByCategoriaAndCorujaoTrue(CategoriaPC categoria);

}
