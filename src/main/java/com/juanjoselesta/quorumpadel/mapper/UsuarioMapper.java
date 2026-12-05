package com.juanjoselesta.quorumpadel.mapper;

import com.juanjoselesta.quorumpadel.dto.UsuarioRegistroDTO;
import com.juanjoselesta.quorumpadel.model.Usuario;
import org.springframework.stereotype.Component;

// Bean gestionado por Spring para para poder inyectarlo directamente en UsuarioServiceImpl
@Component
public class UsuarioMapper {

    // Conversion de entidad a DTO
    public UsuarioRegistroDTO toDTO(Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        String rolVisible = "USER";
        if (usuario.getRoles() != null && usuario.getRoles().stream()
                .anyMatch(r -> "ADMIN".equalsIgnoreCase(r.getNombre()))) {
            rolVisible = "ADMIN";
        }
        return UsuarioRegistroDTO.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .rol(rolVisible)
                .build();
    }

    // Conversion de DTO a entidad
    public Usuario toEntity(UsuarioRegistroDTO dto) {
        if (dto == null) {
            return null;
        }
        return Usuario.builder()
                .id(dto.getId())
                .nombre(dto.getNombre())
                .email(dto.getEmail())
                .password(dto.getPassword())
                .build();
    }
}
