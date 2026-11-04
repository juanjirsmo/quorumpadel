package com.juanjoselesta.quorumpadel.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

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
    private LocalDateTime createdAt = LocalDateTime.now();

    // Constructor vacio, getters y setters
    public Voto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(String diaSemana) {
        this.diaSemana = diaSemana;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
