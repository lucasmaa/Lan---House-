package com.lanhouse.controller;

import com.lanhouse.dto.request.ClienteLoginRequestDTO;
import com.lanhouse.dto.request.LoginRequestDTO;
import com.lanhouse.dto.request.TrocaSenhaRequestDTO;
import com.lanhouse.dto.response.OperadorResponseDTO;
import com.lanhouse.dto.response.UsuarioResponseDTO;
import com.lanhouse.exception.EstadoInvalidoException;
import com.lanhouse.exception.RecursoNaoEncontradoException;
import com.lanhouse.mapper.OperadorMapper;
import com.lanhouse.mapper.UsuarioMapper;
import com.lanhouse.model.entity.Operador;
import com.lanhouse.model.entity.Usuario;
import com.lanhouse.repository.OperadorRepository;
import com.lanhouse.repository.UsuarioRepository;
import com.lanhouse.service.OperadorService;
import com.lanhouse.service.impl.UsuarioAutenticadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final OperadorRepository operadorRepository;
    private final SecurityContextRepository securityContextRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final OperadorService operadorService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    @PostMapping("/login")
    public OperadorResponseDTO login(@RequestBody @Valid LoginRequestDTO dto, HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getSenha())
        );
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        Operador operador = operadorRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Operador não encontrado"));
        return OperadorMapper.toResponseDTO(operador);
    }

    @PostMapping("/cliente/login")
    public UsuarioResponseDTO loginCliente(@RequestBody @Valid ClienteLoginRequestDTO dto, HttpServletRequest request, HttpServletResponse response) {
        Usuario usuario = usuarioRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Email ou PIN inválidos"));

        if (!passwordEncoder.matches(dto.getPin(), usuario.getPin())) {
            throw new BadCredentialsException("Email ou PIN inválidos");
        }

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                usuario.getEmail(), null,
                java.util.List.of(new SimpleGrantedAuthority("ROLE_CLIENTE"))
        );
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        return UsuarioMapper.toResponseDTO(usuario);
    }

    /** Dados do CLIENTE logado (inclui o saldo), para o app do usuário. */
    @GetMapping("/cliente/me")
    public UsuarioResponseDTO clienteMe() {
        return UsuarioMapper.toResponseDTO(usuarioAutenticadoService.obterUsuarioLogado());
    }

    @GetMapping("/me")
    public OperadorResponseDTO me() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Operador operador = operadorRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Operador não encontrado"));
        return OperadorMapper.toResponseDTO(operador);
    }

    /**
     * Confere credenciais de um GERENTE digitadas na hora para autorizar uma ação pontual
     * (ex.: cadastrar operador). Não mexe na sessão: quem está logado continua logado.
     * Qualquer falha (e-mail inexistente, senha errada ou perfil CAIXA) gera a mesma
     * mensagem, para não revelar qual parte falhou.
     */
    @PostMapping("/autorizar-gerente")
    public ResponseEntity<Void> autorizarGerente(@RequestBody @Valid LoginRequestDTO dto) {
        operadorService.validarCredenciaisGerente(dto.getEmail(), dto.getSenha());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/senha")
    public ResponseEntity<Void> trocarSenha(@RequestBody @Valid TrocaSenhaRequestDTO dto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Operador operador = operadorRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Operador não encontrado"));

        if (!passwordEncoder.matches(dto.getSenhaAtual(), operador.getSenha())) {
            throw new EstadoInvalidoException("Senha atual incorreta");
        }

        operador.setSenha(passwordEncoder.encode(dto.getSenhaNova()));
        operadorRepository.save(operador);

        return ResponseEntity.noContent().build();
    }
}