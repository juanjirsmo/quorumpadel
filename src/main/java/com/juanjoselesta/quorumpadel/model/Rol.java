package com.juanjoselesta.quorumpadel.model;

import jakarta.persistence.*;

// Indicamos a java que esta clase es una entidad persistente y que guardara sus datos en una tabla dentro de la base de datos MySQL
@Entity
@Table(name = "roles")
public class Rol {
    // Definimos este atributo como la clase primaria
    @Id
    // Se generara de forma automatica y secuencial
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // Atributo del nombre del rol
    private String nombre;

    // Definimos el constructor vacio, los getters y setters
    public Rol() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
