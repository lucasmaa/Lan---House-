package com.lanhouse.config;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final AuthEntryPointCustomizado authEntryPointCustomizado;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/ws/pc/**").permitAll()
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers("/api/auth/cliente/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/pacotes/**").hasAnyRole("ADM", "CLIENTE")
                        .requestMatchers(HttpMethod.POST, "/api/pacotes/mim").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.GET, "/api/sessoes/minha-ativa").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.GET, "/api/saldo-tempo/mim").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.GET, "/api/auth/cliente/me").hasRole("CLIENTE")
                        .requestMatchers("/api/**").hasRole("ADM")
                        .anyRequest().authenticated()
                )
                // CORS fica no lanhouse-gateway (porta 8080), que é a única origem que o navegador chama.
                // API JSON consumida por uma SPA na mesma rede local (RNF09): sem cookies
                // de terceiros nem navegação por formulário entre origens, o risco que o
                // CSRF endereça não se aplica aqui, então desabilitamos.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(Customizer.withDefaults())
                .exceptionHandling(ex -> ex.authenticationEntryPoint(authEntryPointCustomizado))
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(HttpServletResponse.SC_OK))
                );

        return http.build();
    }
}