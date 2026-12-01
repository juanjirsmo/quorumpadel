package com.juanjoselesta.quorumpadel.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

// Generamos automaticamente toddos los getters y setters
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiaEstadoDTO {

    private String valor;
    private String texto;
    private int totalVotos;
    private String estadoMensaje;

    // Anadimos @Builder.Default obliga al builder a respetar new ArrayList<>(),
    // garantizando que pista1, pista2 y listaEspera nunca sean null y evitando
    // un NullPointerException en la vista Thymeleaf al recorrerlas o consultar
    // su tamano
    @Builder.Default
    private List<String> pista1 = new ArrayList<>();

    @Builder.Default
    private List<String> pista2 = new ArrayList<>();

    @Builder.Default
    private List<String> listaEspera = new ArrayList<>();

    private boolean usuarioApuntado;
}
