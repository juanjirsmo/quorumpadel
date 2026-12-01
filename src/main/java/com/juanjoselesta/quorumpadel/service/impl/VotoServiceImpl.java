package com.juanjoselesta.quorumpadel.service.impl;

import com.juanjoselesta.quorumpadel.dto.DiaEstadoDTO;
import com.juanjoselesta.quorumpadel.dto.VotoDTO;
import com.juanjoselesta.quorumpadel.exception.ResourceNotFoundException;
import com.juanjoselesta.quorumpadel.mapper.VotoMapper;
import com.juanjoselesta.quorumpadel.model.Usuario;
import com.juanjoselesta.quorumpadel.model.Voto;
import com.juanjoselesta.quorumpadel.repository.UsuarioRepository;
import com.juanjoselesta.quorumpadel.repository.VotoRepository;
import com.juanjoselesta.quorumpadel.service.VotoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VotoServiceImpl implements VotoService {

    private final VotoRepository votoRepository;
    private final UsuarioRepository usuarioRepository;
    private final VotoMapper votoMapper;

    @Override
    public List<VotoDTO> obtenerTodos() {
        return votoRepository.findAll().stream()
                .map(votoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<VotoDTO> obtenerPorDia(String diaSemana) {
        return votoRepository.findByDiaSemanaOrderByCreatedAtAsc(diaSemana).stream()
                .map(votoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<DiaEstadoDTO> obtenerEstadoProximosDias(int numDias, String emailUsuarioActual) {
        eliminarVotosPasados();
        LocalDate hoy = LocalDate.now();
        Locale localeEs = Locale.of("es", "ES");
        List<DiaEstadoDTO> listaDiasEstado = new ArrayList<>();

        for (int i = 0; i < numDias; i++) {
            LocalDate fecha = hoy.plusDays(i);
            String fechaStr = fecha.toString();

            String nombreDia = fecha.getDayOfWeek().getDisplayName(TextStyle.FULL, localeEs);
            nombreDia = nombreDia.substring(0, 1).toUpperCase() + nombreDia.substring(1);
            String textoLegible = nombreDia + " " + fecha.getDayOfMonth() + " de "
                    + fecha.getMonth().getDisplayName(TextStyle.FULL, localeEs);

            List<Voto> votosDelDia = votoRepository.findByDiaSemanaOrderByCreatedAtAsc(fechaStr);
            int totalVotos = votosDelDia.size();

            List<String> nombresJugadores = new ArrayList<>();
            boolean usuarioApuntadoEsteDia = false;

            for (Voto v : votosDelDia) {
                if (v.getUsuario() != null) {
                    nombresJugadores.add(v.getUsuario().getNombre());
                    if (emailUsuarioActual != null && emailUsuarioActual.equals(v.getUsuario().getEmail())) {
                        usuarioApuntadoEsteDia = true;
                    }
                }
            }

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

            String estadoMensaje;
            if (totalVotos < 4) {
                estadoMensaje = "Faltan jugadores para quórum (Mínimo 4)";
            } else if (totalVotos < 8) {
                estadoMensaje = "¡Quórum alcanzado! Pista 1 confirmada";
            } else {
                estadoMensaje = "¡Partidos completos! Abierta lista de espera";
            }

            listaDiasEstado.add(DiaEstadoDTO.builder()
                    .valor(fechaStr)
                    .texto(textoLegible)
                    .totalVotos(totalVotos)
                    .estadoMensaje(estadoMensaje)
                    .pista1(pista1)
                    .pista2(pista2)
                    .listaEspera(listaEspera)
                    .usuarioApuntado(usuarioApuntadoEsteDia)
                    .build());
        }

        return listaDiasEstado;
    }

    @Override
    @Transactional
    public void registrarVoto(String emailUsuario, String diaSemana) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario);
        if (usuario == null) {
            throw new ResourceNotFoundException("No se encontró el usuario con email: " + emailUsuario);
        }

        LocalDate fechaVoto;
        try {
            fechaVoto = LocalDate.parse(diaSemana); // Valida formato yyyy-MM-dd
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Formato de fecha inválido para el día: " + diaSemana, ex);
        }

        String fechaNormalizada = fechaVoto.toString();

        if (votoRepository.existsByUsuarioAndDiaSemana(usuario, diaSemana)) {
            throw new IllegalStateException("Usuario ya apuntado para esta fecha");
        }

        Voto nuevoVoto = Voto.builder()
                .usuario(usuario)
                .diaSemana(fechaNormalizada)
                .createdAt(LocalDateTime.now())
                .build();

        votoRepository.save(nuevoVoto);
        log.info("Voto registrado para {} en {}", emailUsuario, diaSemana);
    }

    @Override
    @Transactional
    public void eliminarVoto(String emailUsuario, String diaSemana) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario);
        if (usuario == null) {
            throw new ResourceNotFoundException("No se encontró el usuario con email: " + emailUsuario);
        }

        Long usuarioId = usuario.getId();
        if (usuarioId == null) {
            log.warn("El usuario {} no tiene ID asignado; no se pueden eliminar votos.", emailUsuario);
            return;
        }

        List<Voto> votos = votoRepository.findByDiaSemanaOrderByCreatedAtAsc(diaSemana);
        votos.stream()
                .filter(voto -> voto.getUsuario() != null && voto.getUsuario().getId() != null
                        && voto.getUsuario().getId().equals(usuario.getId()))
                .findFirst()
                .ifPresent(votoRepository::delete);

        log.info("Voto eliminado para {} en {}", emailUsuario, diaSemana);
    }

    @Override
    @Transactional
    public void eliminarPorIdAdmin(Long id) {
        votoRepository.findById(id)
                .ifPresentOrElse(
                        votoRepository::delete,
                        () -> {
                            throw new ResourceNotFoundException("No se encontró el voto con ID: " + id);
                        });
        log.info("Voto con ID {} eliminado por administrador", id);
    }

    @Override
    @Transactional
    public void eliminarVotosPasados() {
        String hoyStr = LocalDate.now().toString();
        votoRepository.deleteByDiaSemanaBefore(hoyStr);
        log.info("Eliminados los votos anteriores a {}", hoyStr);
    }
}
