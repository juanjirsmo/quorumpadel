package com.juanjoselesta.quorumpadel.service;

import com.juanjoselesta.quorumpadel.dto.DiaEstadoDTO;
import com.juanjoselesta.quorumpadel.dto.VotoDTO;
import java.util.List;

public interface VotoService {
    List<VotoDTO> obtenerTodos();

    List<VotoDTO> obtenerPorDia(String diaSemana);

    List<DiaEstadoDTO> obtenerEstadoProximosDias(int numDias, String emailUsuarioActual);

    void registrarVoto(String emailUsuario, String diaSemana);

    void eliminarVoto(String emailUsuario, String diaSemana);

    void eliminarPorIdAdmin(Long id);

    void eliminarVotosPasados();
}
