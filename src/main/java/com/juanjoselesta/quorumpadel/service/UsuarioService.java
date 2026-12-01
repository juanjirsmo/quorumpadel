package com.juanjoselesta.quorumpadel.service;

import com.juanjoselesta.quorumpadel.dto.UsuarioRegistroDTO;
import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    List<UsuarioRegistroDTO> obtenerTodos();

    Optional<UsuarioRegistroDTO> obtenerPorId(Long id);

    UsuarioRegistroDTO registrar(UsuarioRegistroDTO dto);

    void borrar(Long id);
}
