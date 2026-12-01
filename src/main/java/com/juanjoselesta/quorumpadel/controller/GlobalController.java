package com.juanjoselesta.quorumpadel.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.security.Principal;

// Utilizamos este controlador global para inyectar automaticamente
// en el model de todas las vistas el nombre del usuario autenticado (usuarioActual) 
// y si tiene rol de administrador (esAdmin), para evitar repetir esa logica en cada 
// controlador.
@ControllerAdvice
public class GlobalController {

    // El valor devuelto por este metodo lo anadimos automaticamente al Model
    // bajo el nombre usuarioActual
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
