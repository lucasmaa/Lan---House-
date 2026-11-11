package com.lanhouse.service.impl;

import com.lanhouse.model.entity.Operador;
import com.lanhouse.repository.OperadorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OperadorDetailsService implements UserDetailsService {

    private final OperadorRepository operadorRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Operador operador = operadorRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Operador não encontrado: " + email));

        return new User(
                operador.getEmail(),
                operador.getSenha(),
                List.of(new SimpleGrantedAuthority("ROLE_ADM"))
        );
    }
}