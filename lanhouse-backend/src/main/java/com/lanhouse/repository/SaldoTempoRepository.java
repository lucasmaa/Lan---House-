package com.lanhouse.repository;

import com.lanhouse.model.entity.SaldoTempo;
import com.lanhouse.model.entity.Usuario;
import com.lanhouse.model.enums.CategoriaPC;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SaldoTempoRepository extends JpaRepository<SaldoTempo, Long> {

    Optional<SaldoTempo> findByUsuarioAndCategoria(Usuario usuario, CategoriaPC categoria);

    List<SaldoTempo> findByUsuario(Usuario usuario);

}
