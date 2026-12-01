package com.juanjoselesta.quorumpadel.model;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
// Indicamos a java que esta clase es una entidad persistente y que guardara sus
// datos en una tabla dentro de la base de datos MySQL
@Entity
// Asociamos esta entidad a la tabla roles de la base de datos
@Table(name = "roles")
public class Rol {
    // Definimos este atributo como la clase primaria
    @Id
    // Se generara de forma automatica y secuencial
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // Atributo del nombre del rol
    @Column(nullable = false, unique = true)
    private String nombre;

}
