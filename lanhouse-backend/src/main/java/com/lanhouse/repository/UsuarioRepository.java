package com.lanhouse.repository;

import com.lanhouse.model.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {


    List<Usuario> findByNomeContainingIgnoreCase(String nome);

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    // E-mail já usado por OUTRO usuário (ignora o próprio id), usado na edição.
    boolean existsByEmailAndIdNot(String email, Long id);
}
