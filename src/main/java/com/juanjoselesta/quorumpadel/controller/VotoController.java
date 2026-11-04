package com.juanjoselesta.quorumpadel.controller;

import com.juanjoselesta.quorumpadel.model.Usuario;
import com.juanjoselesta.quorumpadel.model.Voto;
import com.juanjoselesta.quorumpadel.repository.UsuarioRepository;
import com.juanjoselesta.quorumpadel.repository.VotoRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class VotoController {

    private final VotoRepository votoRepository;
    private final UsuarioRepository usuarioRepository;

    public VotoController(VotoRepository votoRepository, UsuarioRepository usuarioRepository) {
        this.votoRepository = votoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Metodo para registrar un voto
    @PostMapping("/votar")
    public String registrarVoto(@RequestParam String diaSemana, Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            Usuario usuario = usuarioRepository.findByEmail(email);

            // Comprobamos si ese usuario habia votado previamente
            if (usuario != null) {
                boolean yaVotado = votoRepository.existsByUsuarioAndDiaSemana(usuario, diaSemana);

                // Si no habia votado, registramos el voto con fecha y hora exactos para ordenar
                // cronologicamente
                if (!yaVotado) {
                    Voto nuevoVoto = new Voto();
                    nuevoVoto.setUsuario(usuario);
                    nuevoVoto.setDiaSemana(diaSemana);
                    nuevoVoto.setCreatedAt(LocalDateTime.now());

                    votoRepository.save(nuevoVoto);
                    // Si ya habia votado, enviamos un mensaje de error
                } else {
                    redirectAttributes.addFlashAttribute("errorMensaje", "Usuario ya apuntado para esta fecha");
                }
            }
        }
        return "redirect:/";
    }

    // Metodo para eliminar un voto
    @PostMapping("/votar/eliminar")
    public String eliminarVoto(@RequestParam("diaSemana") String diaSemana, Principal principal) {
        if (principal != null) {
            // identificamos al usuario conectado a traves de su email
            String email = principal.getName();
            Usuario usuario = usuarioRepository.findByEmail(email);

            if (usuario != null) {
                // Buscamos y borramos el voto de este usuario para este dia especifico
                List<Voto> votos = votoRepository.findByDiaSemana(diaSemana);
                for (Voto voto : votos) {
                    if (voto.getUsuario().getId().equals(usuario.getId())) {
                        votoRepository.delete(voto);
                        break;
                    }
                }
            }
        }
        return "redirect:/";
    }
}
