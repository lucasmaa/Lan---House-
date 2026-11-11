package com.lanhouse.service.impl;

import com.lanhouse.dto.request.UsuarioAtualizacaoDTO;
import com.lanhouse.dto.request.UsuarioRequestDTO;
import com.lanhouse.dto.response.UsuarioResponseDTO;
import com.lanhouse.exception.EstadoInvalidoException;
import com.lanhouse.exception.RecursoNaoEncontradoException;
import com.lanhouse.mapper.UsuarioMapper;
import com.lanhouse.model.entity.Usuario;
import com.lanhouse.model.enums.TipoUsuario;
import com.lanhouse.repository.UsuarioRepository;
import com.lanhouse.service.UsuarioService;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;


    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: id " + id));
        return UsuarioMapper.toResponseDTO(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> buscarPorNome(String nome) {
        return usuarioRepository.findByNomeContainingIgnoreCase(nome).stream()
                .map(UsuarioMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {
        if (usuarioRepository.existsByEmail(dto.getEmail())){
            throw new EstadoInvalidoException("Email já cadastrado: " + dto.getEmail());
        }
        String pinHash = passwordEncoder.encode(dto.getPin());
        Usuario usuario = Usuario.builder()
                .nome(dto.getNome())
                .email(dto.getEmail())
                .pin(pinHash)
                .dataNascimento(dto.getDataNascimento())
                .dataCadastro(LocalDateTime.now())
                .tipoUsuario(dto.getTipoUsuario() != null ? dto.getTipoUsuario() : TipoUsuario.NORMAL)
                .build();
        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        return UsuarioMapper.toResponseDTO(usuarioSalvo);
    }

    @Override
    @Transactional
    public UsuarioResponseDTO atualizar(Long id, UsuarioAtualizacaoDTO dto) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: id " + id));

        // Só consulta se o e-mail mudou; o próprio id fica de fora da checagem.
        if (!dto.getEmail().equals(usuario.getEmail())
                && usuarioRepository.existsByEmailAndIdNot(dto.getEmail(), id)) {
            throw new EstadoInvalidoException("Email já cadastrado: " + dto.getEmail());
        }

        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        usuario.setTipoUsuario(dto.getTipoUsuario());
        return UsuarioMapper.toResponseDTO(usuarioRepository.save(usuario));
    }



}
