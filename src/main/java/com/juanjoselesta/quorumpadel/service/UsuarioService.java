package com.juanjoselesta.quorumpadel.service;

import com.juanjoselesta.quorumpadel.dto.UsuarioRegistroDTO;
import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    List<UsuarioRegistroDTO> obtenerTodos();

    Optional<UsuarioRegistroDTO> obtenerPorId(Long id);

    Optional<UsuarioRegistroDTO> obtenerPorEmail(String email);

    UsuarioRegistroDTO registrar(UsuarioRegistroDTO dto);

    void borrar(Long id);

    void borrarAdmin(Long id, String emailAdminActual);

    void borrarPropioPerfil(Long idConfirmado, String emailAutenticado);

    void cambiarRol(Long usuarioId, String nuevoRol, String emailAdminActual);
}
