package com.juanjoselesta.quorumpadel.service.impl;

import com.juanjoselesta.quorumpadel.dto.UsuarioRegistroDTO;
import com.juanjoselesta.quorumpadel.exception.ResourceNotFoundException;
import com.juanjoselesta.quorumpadel.mapper.UsuarioMapper;
import com.juanjoselesta.quorumpadel.model.Rol;
import com.juanjoselesta.quorumpadel.model.Usuario;
import com.juanjoselesta.quorumpadel.repository.RolRepository;
import com.juanjoselesta.quorumpadel.repository.UsuarioRepository;
import com.juanjoselesta.quorumpadel.repository.VotoRepository;
import com.juanjoselesta.quorumpadel.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final VotoRepository votoRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    private boolean tieneRolAdmin(Usuario usuario) {
        return usuario.getRoles() != null && usuario.getRoles().stream()
                .anyMatch(r -> "ADMIN".equalsIgnoreCase(r.getNombre()));
    }

    private long contarAdministradores() {
        return usuarioRepository.findAll().stream()
                .filter(this::tieneRolAdmin)
                .count();
    }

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
    public Optional<UsuarioRegistroDTO> obtenerPorEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email);
        return Optional.ofNullable(usuario).map(usuarioMapper::toDTO);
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
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario con ID: " + id));

        if (tieneRolAdmin(usuario) && contarAdministradores() <= 1) {
            throw new IllegalStateException("No se puede eliminar al último administrador del sistema.");
        }

        votoRepository.deleteByUsuario(usuario);

        if (usuario.getRoles() != null) {
            usuario.getRoles().clear();
        }

        usuarioRepository.delete(usuario);
        log.info("Usuario con ID {} ({}) y todos sus votos eliminados.", id, usuario.getEmail());
    }

    @Override
    @Transactional
    public void borrarAdmin(Long id, String emailAdminActual) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario con ID: " + id));

        if (usuario.getEmail() != null && usuario.getEmail().equalsIgnoreCase(emailAdminActual)) {
            throw new IllegalStateException("No puedes eliminar tu propia cuenta de administrador desde este panel.");
        }

        borrar(id);
    }

    @Override
    @Transactional
    public void borrarPropioPerfil(Long idConfirmado, String emailAutenticado) {
        Usuario usuarioAutenticado = usuarioRepository.findByEmail(emailAutenticado);
        if (usuarioAutenticado == null) {
            throw new ResourceNotFoundException("No se encontró el usuario autenticado: " + emailAutenticado);
        }

        if (idConfirmado == null || !usuarioAutenticado.getId().equals(idConfirmado)) {
            throw new AccessDeniedException("No tienes permiso para eliminar otra cuenta distinta a la tuya.");
        }

        borrar(usuarioAutenticado.getId());
    }

    @Override
    @Transactional
    public void cambiarRol(Long usuarioId, String nuevoRol, String emailAdminActual) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario con ID: " + usuarioId));

        String rolNormalizado = "ADMIN".equalsIgnoreCase(nuevoRol) ? "ADMIN" : "USER";

        if (tieneRolAdmin(usuario) && !"ADMIN".equals(rolNormalizado)) {
            if (contarAdministradores() <= 1) {
                throw new IllegalStateException("No puedes quitar el rol ADMIN al último administrador del sistema.");
            }
            if (usuario.getEmail() != null && usuario.getEmail().equalsIgnoreCase(emailAdminActual)) {
                throw new IllegalStateException("No puedes quitarte tu propio rol de administrador.");
            }
        }

        Rol rolEntidad = rolRepository.findByNombre(rolNormalizado);
        if (rolEntidad == null) {
            rolEntidad = new Rol();
            rolEntidad.setNombre(rolNormalizado);
            rolRepository.save(rolEntidad);
        }

        Set<Rol> rolesActualizados = new HashSet<>();
        rolesActualizados.add(rolEntidad);
        usuario.setRoles(rolesActualizados);
        usuarioRepository.save(usuario);
        log.info("Rol de usuario {} actualizado a {} por {}", usuario.getEmail(), rolNormalizado, emailAdminActual);
    }
}