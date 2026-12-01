package com.juanjoselesta.quorumpadel.controller;

import com.juanjoselesta.quorumpadel.service.VotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class VotoController {

    private final VotoService votoService;

    // 1. Metodo para registrar el voto
    @PostMapping("/votar")
    public String registrarVoto(@RequestParam("diaSemana") String diaSemana,
            // Con esto, recibimos el estado de autenticacion actual de Spring Security
            Authentication authentication,
            RedirectAttributes flash) {
        if (authentication != null && authentication.isAuthenticated()) {
            try {
                votoService.registrarVoto(authentication.getName(), diaSemana);
                flash.addFlashAttribute("success", "Te has apuntado correctamente para " + diaSemana);
            } catch (IllegalStateException ex) {
                flash.addFlashAttribute("errorMensaje", ex.getMessage());
            }
        }
        return "redirect:/";
    }

    // 2. Metodo para eliminar voto
    @PostMapping("/votar/eliminar")
    public String eliminarVoto(@RequestParam("diaSemana") String diaSemana,
            Authentication authentication,
            RedirectAttributes flash) {
        if (authentication != null && authentication.isAuthenticated()) {
            votoService.eliminarVoto(authentication.getName(), diaSemana);
            flash.addFlashAttribute("success", "Te has desapuntado de " + diaSemana);
        }
        return "redirect:/";
    }
}
