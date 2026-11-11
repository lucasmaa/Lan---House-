package com.lanhouse.repository;

import com.lanhouse.model.entity.PC;
import com.lanhouse.model.entity.Sessao;
import com.lanhouse.model.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SessaoRepository extends JpaRepository<Sessao, Long> {

    List<Sessao> findByAtivaTrue();

    Optional<Sessao> findByPcAndAtivaTrue(PC pc);

    List<Sessao> findByUsuarioId(Long id);

    Optional<Sessao> findByUsuarioAndAtivaTrue(Usuario usuario);

}
