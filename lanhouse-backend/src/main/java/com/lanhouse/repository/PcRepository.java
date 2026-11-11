package com.lanhouse.repository;

import com.lanhouse.model.entity.PC;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PcRepository extends JpaRepository<PC, Long> {

    Optional<PC> findByNome(String nome);

    boolean existsByNome(String nome);
}
