package com.juanjoselesta.quorumpadel.service.impl;

import com.juanjoselesta.quorumpadel.dto.UsuarioRegistroDTO;
import com.juanjoselesta.quorumpadel.exception.ResourceNotFoundException;
import com.juanjoselesta.quorumpadel.mapper.UsuarioMapper;
import com.juanjoselesta.quorumpadel.model.Rol;
import com.juanjoselesta.quorumpadel.model.Usuario;
import com.juanjoselesta.quorumpadel.repository.RolRepository;
import com.juanjoselesta.quorumpadel.repository.UsuarioRepository;
import com.juanjoselesta.quorumpadel.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UsuarioRegistroDTO> obtenerTodos() {
        return usuarioRepository.findAll().stream()
                .map(usuarioMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<UsuarioRegistroDTO> obtenerPorId(Long id) {
        return usuarioRepository.findById(id).map(usuarioMapper::toDTO);
    }

    @Override
    @Transactional
    public UsuarioRegistroDTO registrar(UsuarioRegistroDTO dto) {
        if (usuarioRepository.findByEmail(dto.getEmail()) != null) {
            throw new IllegalArgumentException("El correo electrónico ya está registrado en el sistema.");
        }

        Usuario usuario = usuarioMapper.toEntity(dto);
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));

        Rol rolUser = rolRepository.findByNombre("USER");
        if (rolUser == null) {
            rolUser = new Rol();
            rolUser.setNombre("USER");
            rolRepository.save(rolUser);
        }
        usuario.setRoles(new HashSet<>(Collections.singletonList(rolUser)));

        Usuario guardado = usuarioRepository.save(usuario);
        log.info("Registrando usuario: {}", dto.getEmail());
        return usuarioMapper.toDTO(guardado);
    }

    @Override
    @Transactional
    public void borrar(Long id) {
        usuarioRepository.findById(id)
                .ifPresentOrElse(
                        usuarioRepository::delete,
                        () -> {
                            throw new ResourceNotFoundException("No se encontró el usuario con ID: " + id);
                        });
    }
}
