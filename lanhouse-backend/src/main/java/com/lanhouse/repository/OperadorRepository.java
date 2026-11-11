package com.lanhouse.repository;

import com.lanhouse.model.entity.Operador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OperadorRepository extends JpaRepository<Operador, Long> {

    Optional<Operador> findByEmail(String email);
}