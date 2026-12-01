package com.juanjoselesta.quorumpadel.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VotoDTO {

    private Long id;

    @NotBlank(message = "El día de la semana es obligatorio")
    private String diaSemana;

    private String usuarioNombre;

    private LocalDateTime createdAt;
}
