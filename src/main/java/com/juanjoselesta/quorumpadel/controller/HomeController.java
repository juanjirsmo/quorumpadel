package com.juanjoselesta.quorumpadel.controller;

import com.juanjoselesta.quorumpadel.model.Voto;
import com.juanjoselesta.quorumpadel.repository.VotoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
public class HomeController {

    private final VotoRepository votoRepository;

    public HomeController(VotoRepository votoRepository) {
        this.votoRepository = votoRepository;
    }

    // Metodo
    @GetMapping("/")
    public String verInicio(Model model, Principal principal) {
        // Capturamos la fecha actual y la formateamos a espanol
        LocalDate hoy = LocalDate.now();
        Locale localeEs = Locale.of("es", "ES");

        // Obtenemos el email del usuario conectado (si ha iniciado sesion)
        String emailUsuarioActual = (principal != null) ? principal.getName() : null;

        // Creamos una lista para guaradar informacion de cada uno de los dias de la
        // semana
        List<Map<String, Object>> listaDiasEstado = new ArrayList<>();

        // Bucle para recorrer los proximos 7 dias y ponre en mayuscula la primera letra
        // del dia
        for (int i = 0; i < 7; i++) {
            LocalDate fecha = hoy.plusDays(i);
            String fechaStr = fecha.toString();

            String nombreDia = fecha.getDayOfWeek().getDisplayName(TextStyle.FULL, localeEs);
            nombreDia = nombreDia.substring(0, 1).toUpperCase() + nombreDia.substring(1);
            String textoLegible = nombreDia + " " + fecha.getDayOfMonth() + " de "
                    + fecha.getMonth().getDisplayName(TextStyle.FULL, localeEs);

            // Consultamos en la base de datos los votos emitidos en la fecha concreta
            List<Voto> votosDelDia = votoRepository.findByDiaSemana(fechaStr);
            int totalVotos = votosDelDia.size();

            // Recorremos los votos de ese dia y comrobamos si el usuario conectado se habia
            // apuntado previamente para ostrarle el boton de desapuntarse si es asi
            List<String> nombresJugadores = new ArrayList<>();
            boolean usuarioApuntadoEsteDia = false;

            for (Voto v : votosDelDia) {
                nombresJugadores.add(v.getUsuario().getNombre());

                // Comprobamos si este voto es del usuario que está logueado ahora mismo
                if (emailUsuarioActual != null && v.getUsuario().getEmail().equals(emailUsuarioActual)) {
                    usuarioApuntadoEsteDia = true;
                }
            }

            // Dividimos jugadores en Pista 1, Pista 2 y Lista de Espera segun orden
            // cronologico
            List<String> pista1 = new ArrayList<>();
            List<String> pista2 = new ArrayList<>();
            List<String> listaEspera = new ArrayList<>();

            for (int j = 0; j < nombresJugadores.size(); j++) {
                if (j < 4) {
                    pista1.add(nombresJugadores.get(j));
                } else if (j < 8) {
                    pista2.add(nombresJugadores.get(j));
                } else {
                    listaEspera.add(nombresJugadores.get(j));
                }
            }

            // Mensajes segun el numero de jugadores apuntados
            String estadoMensaje;
            if (totalVotos < 4) {
                estadoMensaje = "Faltan jugadores para quórum (Mínimo 4)";
            } else if (totalVotos < 8) {
                estadoMensaje = "¡Quórum alcanzado! Pista 1 confirmada";
            } else {
                estadoMensaje = "¡Partidos completos! Abierta lista de espera";
            }

            // Recogemos toda la informacion y la enviamos a la vista principal ("index")
            Map<String, Object> datosDia = new HashMap<>();
            datosDia.put("valor", fechaStr);
            datosDia.put("texto", textoLegible);
            datosDia.put("totalVotos", totalVotos);
            datosDia.put("estadoMensaje", estadoMensaje);
            datosDia.put("pista1", pista1);
            datosDia.put("pista2", pista2);
            datosDia.put("listaEspera", listaEspera);
            datosDia.put("usuarioApuntado", usuarioApuntadoEsteDia); // <-- ¡Booleano limpio y seguro!

            listaDiasEstado.add(datosDia);
        }

        model.addAttribute("diasDisponibles", listaDiasEstado);
        return "index";
    }
}
