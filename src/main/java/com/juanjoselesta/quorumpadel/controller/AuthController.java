package com.juanjoselesta.quorumpadel.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {
    // Metodo para mostrar la vista de login
    @GetMapping("/login")
    public String mostrarLogin() {
        return "auth/login";
    }

    @GetMapping("accessError")
    public String accesoDenegado() {
        return "error/accessError";
    }
}
