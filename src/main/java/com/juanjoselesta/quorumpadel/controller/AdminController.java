package com.juanjoselesta.quorumpadel.controller;

import com.juanjoselesta.quorumpadel.service.UsuarioService;
import com.juanjoselesta.quorumpadel.service.VotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final VotoService votoService;
    private final UsuarioService usuarioService;

    @GetMapping("/votos")
    public String verTodosLosVotos(Model model) {
        model.addAttribute("votos", votoService.obtenerTodos());
        return "admin/votos";
    }

    @PostMapping("/votos/eliminar/{id}")
    public String eliminarVoto(@PathVariable Long id, RedirectAttributes flash) {
        votoService.eliminarPorIdAdmin(id);
        flash.addFlashAttribute("success", "Voto eliminado correctamente");
        return "redirect:/admin/votos";
    }

    @GetMapping("/usuarios")
    public String verTodosLosUsuarios(Model model, Authentication authentication) {
        model.addAttribute("usuarios", usuarioService.obtenerTodos());
        model.addAttribute("emailActual", authentication != null ? authentication.getName() : "");
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/rol")
    public String cambiarRolUsuario(@PathVariable Long id,
            @RequestParam("rol") String rol,
            Authentication authentication,
            RedirectAttributes flash) {
        try {
            usuarioService.cambiarRol(id, rol, authentication.getName());
            flash.addFlashAttribute("success", "Rol de usuario actualizado correctamente.");
        } catch (IllegalStateException ex) {
            flash.addFlashAttribute("errorMensaje", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Long id,
            Authentication authentication,
            RedirectAttributes flash) {
        try {
            usuarioService.borrarAdmin(id, authentication.getName());
            flash.addFlashAttribute("success", "Usuario y sus votos eliminados correctamente.");
        } catch (IllegalStateException ex) {
            flash.addFlashAttribute("errorMensaje", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}