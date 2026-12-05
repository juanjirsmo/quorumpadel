package com.juanjoselesta.quorumpadel.controller;

import com.juanjoselesta.quorumpadel.dto.UsuarioRegistroDTO;
import com.juanjoselesta.quorumpadel.service.UsuarioService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    // 1. Metodo para mostrar el formulario de registro
    @GetMapping("/registro")
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("usuarioRegistroDTO", new UsuarioRegistroDTO());
        return "auth/registro";
    }

    // 2. Metodo para procesar el envio del formulario
    @PostMapping("/registro")
    // Recogemos los datos enviados en el POST y los vinculamos al objeto
    // UsuarioRegistroDTO
    // Con @Valid, validamos el DTO con las restricciones declaradss en
    // UsuarioRegistroDTO
    public String registrarUsuario(@Valid @ModelAttribute("usuarioRegistroDTO") UsuarioRegistroDTO usuarioRegistroDTO,
            // Guardamos el resultado de esas validaciones
            BindingResult result,
            // Con esto permitimos anadir atributos temporales (flash) que sobreviven
            // solamente a la siguiente redireccion
            RedirectAttributes flash) {
        // Si fallan las anotaciones del DTO (@NotBlank, @Email, @Size), volvemos al
        // formulario
        if (result.hasErrors()) {
            return "auth/registro";
        }
        try {
            usuarioService.registrar(usuarioRegistroDTO);
            flash.addFlashAttribute("success", "Usuario registrado correctamente. Ya puedes iniciar sesión.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            // Si el email ya estaba registrado en la base de datos
            flash.addFlashAttribute("errorMensaje", ex.getMessage());
            // Con redirect evitamos que si refrescamos el navegador, se reenvie el
            // el formulario POST por duplicado.
            return "redirect:/registro";
        }
    }

    // 3. Mostrar perfil del usuario autenticado
    @GetMapping("/perfil")
    public String mostrarPerfil(Authentication authentication, Model model) {
        UsuarioRegistroDTO usuario = usuarioService.obtenerPorEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));
        model.addAttribute("usuario", usuario);
        return "auth/perfil";
    }

    // 4. Auto-borrado de perfil con validación de ID y cierre de sesión automático
    @PostMapping("/perfil/eliminar")
    public String eliminarPropioPerfil(@RequestParam("id") Long id,
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response,
            RedirectAttributes flash) {
        try {
            usuarioService.borrarPropioPerfil(id, authentication.getName());

            // Cierre de sesión automático en Spring Security
            new SecurityContextLogoutHandler().logout(request, response, authentication);

            // Limpiar cookie remember-me si existiera
            Cookie rememberMeCookie = new Cookie("remember-me", null);
            rememberMeCookie.setPath("/");
            rememberMeCookie.setMaxAge(0);
            response.addCookie(rememberMeCookie);

            flash.addFlashAttribute("success", "Tu cuenta y tus inscripciones han sido eliminadas correctamente.");
            return "redirect:/login";
        } catch (IllegalStateException ex) {
            flash.addFlashAttribute("errorMensaje", ex.getMessage());
            return "redirect:/perfil";
        }
    }
}
