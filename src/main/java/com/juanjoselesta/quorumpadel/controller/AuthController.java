package com.juanjoselesta.quorumpadel.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {
    // Metodo para mostrar la vista de loogin
    @GetMapping("/login")
    public String mostrarLogin() {
        return "auth/login";
    }
}
