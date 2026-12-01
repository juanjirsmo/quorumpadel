package com.juanjoselesta.quorumpadel.controller;

import com.juanjoselesta.quorumpadel.service.VotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

// Creamos este controlador para mostrar la pagina principal a todos los usuarios,
// hayan iniciado sesion o no
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final VotoService votoService;

    @GetMapping("/")
    // Principal principal es una interfaz basica de SpringSecuritty
    // (java.security.principal)
    // que nos da el identificador del usuario que ha ibiciado sesion
    public String verInicio(Model model, Principal principal) {
        String emailUsuarioActual = (principal != null) ? principal.getName() : null;
        model.addAttribute("diasDisponibles", votoService.obtenerEstadoProximosDias(7, emailUsuarioActual));
        return "index";
    }
}
