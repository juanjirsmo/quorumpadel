package com.juanjoselesta.quorumpadel.controller;

import com.juanjoselesta.quorumpadel.dto.DiaEstadoDTO;
import com.juanjoselesta.quorumpadel.service.VotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/votos")
@RequiredArgsConstructor
public class VotoAjaxController {

    private final VotoService votoService;

    private DiaEstadoDTO buscarDiaActualizado(String diaSemana, String emailUsuario) {
        // Reutilizamos el cálculo de los próximos días (ajusta el número si usas otro
        // valor en HomeController)
        return votoService.obtenerEstadoProximosDias(7, emailUsuario).stream()
                .filter(d -> d.getValor().equals(diaSemana))
                .findFirst()
                .orElse(null);
    }

    @PostMapping("/votar")
    public ResponseEntity<?> votarAjax(@RequestParam("diaSemana") String diaSemana,
            Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("ok", false, "mensaje", "Debes iniciar sesión para apuntarte."));
        }

        String email = authentication.getName();
        try {
            votoService.registrarVoto(email, diaSemana);
            DiaEstadoDTO diaActualizado = buscarDiaActualizado(diaSemana, email);
            return ResponseEntity.ok(Map.of(
                    "ok", true,
                    "mensaje", "Te has apuntado correctamente.",
                    "dia", diaActualizado));
        } catch (IllegalStateException | IllegalArgumentException ex) {
            DiaEstadoDTO diaActualizado = buscarDiaActualizado(diaSemana, email);
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "mensaje", ex.getMessage(),
                    "dia", diaActualizado));
        }
    }

    @PostMapping("/eliminar")
    public ResponseEntity<?> eliminarVotoAjax(@RequestParam("diaSemana") String diaSemana,
            Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("ok", false, "mensaje", "Debes iniciar sesión para desapuntarte."));
        }

        String email = authentication.getName();
        votoService.eliminarVoto(email, diaSemana);
        DiaEstadoDTO diaActualizado = buscarDiaActualizado(diaSemana, email);

        return ResponseEntity.ok(Map.of(
                "ok", true,
                "mensaje", "Te has desapuntado de este día.",
                "dia", diaActualizado));
    }
}
