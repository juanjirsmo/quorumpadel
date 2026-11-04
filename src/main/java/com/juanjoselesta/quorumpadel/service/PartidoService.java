package com.juanjoselesta.quorumpadel.service;

import com.juanjoselesta.quorumpadel.model.Voto;
import com.juanjoselesta.quorumpadel.repository.VotoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

// Definimos servicios
@Service
public class PartidoService {

    // Inyectamos el VotoRepository
    @Autowired
    private VotoRepository votoRepository;

    // Inicializamos listas vacias para un dia de la semana y los votos que haya
    // registrados
    public Map<String, Object> calcularEstadoDia(String diaSemana) {
        List<Voto> votos = votoRepository.findByDiaSemana(diaSemana);
        int totalVotos = votos.size();

        List<Voto> pista1 = new ArrayList<>();
        List<Voto> pista2 = new ArrayList<>();
        List<Voto> listaEspera = new ArrayList<>();
        String estadoMensaje;

        // Recorremos la lista de jugadores por orden de llegada y los vamos asignando a
        // las listas
        for (int i = 0; i < totalVotos; i++) {
            Voto v = votos.get(i);
            if (i < 4) {
                pista1.add(v);
            } else if (i >= 4 && i < 7) {
                listaEspera.add(v);
            } else if (i >= 7 && i < 11) {
                pista2.add(v);
            } else {
                listaEspera.add(v);
            }
        }

        // Lanzamos un mensaje en funcion del estado de las pistas
        if (totalVotos < 4) {
            estadoMensaje = "Faltan jugadores para quórum (Mínimo 4)";
        } else if (totalVotos >= 4 && totalVotos < 8) {
            estadoMensaje = "¡Pista 1 Confirmada!";
        } else {
            estadoMensaje = "¡Dos pistas abiertas!.";
        }

        // Empaquetamos toda la informacion
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("pista1", pista1);
        resultado.put("pista2", pista2);
        resultado.put("listaEspera", listaEspera);
        resultado.put("estadoMensaje", estadoMensaje);
        resultado.put("totalVotos", totalVotos);

        return resultado;
    }
}
