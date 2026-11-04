package com.juanjoselesta.quorumpadel.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.security.Principal;

// Convertimos el controlador en un asistente global para todos los controladores
@ControllerAdvice
public class GlobalController {

    // Inyeccion global del nombre de usuario
    @ModelAttribute("usuarioActual")
    public String usuarioActual(Principal principal) {
        return principal != null ? principal.getName() : null;
    }

    // Inyeccion global del rol de administracion
    @ModelAttribute("esAdmin")
    public boolean esAdmin(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        // Revisamos si alguno de roles del usuario es el de administrador
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
