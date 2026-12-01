package com.juanjoselesta.quorumpadel.controller;

import com.juanjoselesta.quorumpadel.service.VotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
// Prefijamos todas las rutas de este controlador con "/admin"
@RequestMapping("/admin")
// Reforzamos la regla de SecurityConfig
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    // Declaramos un atributo final de tipo VotoService para que Spring inyecte
    // por constructor, la implementacion correspondiente
    private final VotoService votoService;

    // Metodo para listar los votos
    @GetMapping("/votos")
    public String verTodosLosVotos(Model model) {
        model.addAttribute("votos", votoService.obtenerTodos());
        return "admin/votos";
    }

    // Metodo para eliminar votos
    @PostMapping("/votos/eliminar/{id}")
    public String eliminarVoto(@PathVariable Long id, RedirectAttributes flash) {
        votoService.eliminarPorIdAdmin(id);
        flash.addFlashAttribute("success", "Voto eliminado correctamente");
        return "redirect:/admin/votos";
    }
}
