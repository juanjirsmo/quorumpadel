package com.juanjoselesta.quorumpadel.controller;

import com.juanjoselesta.quorumpadel.repository.VotoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// Indicamos que es un controller para recibir peticiones y devolver vistas
@Controller
// Indicamos que este controlador gestionara las URL´s que comiencen por
// "/admin"
@RequestMapping("/admin")
// Solo podran acceder los usuarios con rol de 'ADMIN'
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    // Permitimos al controlador comunicarse directamente con la base de datos sin
    // necesidad de sentencias SQL
    @Autowired
    private VotoRepository votoRepository;

    // Metodo para listar votos
    @GetMapping("/votos")
    public String verTodosLosVotos(Model model) {
        // Pasamos todos los votos a la vista
        model.addAttribute("votos", votoRepository.findAll());
        return "admin/votos"; // Buscará un archivo en templates/admin/votos.html
    }

    // Metodo para que el admin pueda eliminar un voto por su ID
    @PostMapping("/votos/eliminar/{id}")
    public String eliminarVoto(@PathVariable Long id) {
        votoRepository.deleteById(id);
        return "redirect:/admin/votos";
    }
}
