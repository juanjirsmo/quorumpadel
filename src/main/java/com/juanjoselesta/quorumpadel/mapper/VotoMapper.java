package com.juanjoselesta.quorumpadel.mapper;

import com.juanjoselesta.quorumpadel.dto.VotoDTO;
import com.juanjoselesta.quorumpadel.model.Voto;
import org.springframework.stereotype.Component;

@Component
public class VotoMapper {

    public VotoDTO toDTO(Voto voto) {
        if (voto == null) {
            return null;
        }
        return VotoDTO.builder()
                .id(voto.getId())
                .diaSemana(voto.getDiaSemana())
                .usuarioNombre(voto.getUsuario() != null ? voto.getUsuario().getNombre() : null)
                .createdAt(voto.getCreatedAt())
                .build();
    }

    public Voto toEntity(VotoDTO dto) {
        if (dto == null) {
            return null;
        }
        return Voto.builder()
                .id(dto.getId())
                .diaSemana(dto.getDiaSemana())
                .createdAt(dto.getCreatedAt())
                .build();
    }
}
