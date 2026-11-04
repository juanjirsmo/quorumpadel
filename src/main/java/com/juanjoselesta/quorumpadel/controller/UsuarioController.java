package com.juanjoselesta.quorumpadel.controller;

import com.juanjoselesta.quorumpadel.model.Rol;
import com.juanjoselesta.quorumpadel.model.Usuario;
import com.juanjoselesta.quorumpadel.repository.RolRepository;
import com.juanjoselesta.quorumpadel.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.HashSet;

@Controller
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Metodo para mostrar el formulario de registro
    @GetMapping("/registro")
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "auth/registro";
    }

    // Metodo para procesar el registro
    @PostMapping("/registro")
    public String registrarUsuario(@ModelAttribute Usuario usuario, RedirectAttributes redirectAttributes) {
        // 1. Comprobar si el email ya está registrado en la base de datos
        if (usuarioRepository.findByEmail(usuario.getEmail()) != null) {
            redirectAttributes.addFlashAttribute("errorMensaje",
                    "El correo electrónico ya está registrado en el sistema.");
            return "redirect:/registro";
        }

        // 2. Encriptar la contraseña de forma segura
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        // 3. Buscar o crear el rol por defecto "USER"
        Rol rolUser = rolRepository.findByNombre("USER");
        if (rolUser == null) {
            rolUser = new Rol();
            rolUser.setNombre("USER");
            rolRepository.save(rolUser);
        }
        usuario.setRoles(new HashSet<>(Collections.singletonList(rolUser)));

        // 4. Guardar el usuario en la base de datos
        usuarioRepository.save(usuario);

        return "redirect:/login?registrado";
    }
}
