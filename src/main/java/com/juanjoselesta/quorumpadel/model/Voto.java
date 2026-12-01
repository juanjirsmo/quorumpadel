package com.juanjoselesta.quorumpadel.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "votos")
public class Voto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muchos votos pueden pertenecer a un solo susario
    @ManyToOne
    // Creamos la clave foranea en la tabla votos, apuntando al identificador del
    // usuario que ha votado
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private String diaSemana;

    // Almacenamos el momento exacto en el que se emitio el voto
    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
