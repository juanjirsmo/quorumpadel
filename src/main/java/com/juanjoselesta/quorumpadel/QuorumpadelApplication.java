package com.juanjoselesta.quorumpadel;

import com.juanjoselesta.quorumpadel.model.Rol;
import com.juanjoselesta.quorumpadel.model.Usuario;
import com.juanjoselesta.quorumpadel.repository.RolRepository;
import com.juanjoselesta.quorumpadel.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

@SpringBootApplication
public class QuorumpadelApplication {

	public static void main(String[] args) {
		SpringApplication.run(QuorumpadelApplication.class, args);
	}

	@Bean
	CommandLineRunner init(UsuarioRepository usuarioRepository, RolRepository rolRepository,
			PasswordEncoder passwordEncoder) {
		return args -> {
			// 1. Nos aseguramos de que el rol ADMIN existe en la base de datos
			Rol rolAdmin = rolRepository.findByNombre("ADMIN");
			if (rolAdmin == null) {
				rolAdmin = new Rol();
				rolAdmin.setNombre("ADMIN");
				rolRepository.save(rolAdmin);
			}

			// 2. Si el usuario de prueba no existe, lo creamos con el rol ADMIN
			if (usuarioRepository.findByEmail("juanjo@padel.com") == null) {
				Usuario u = new Usuario();
				u.setNombre("Juanjo Lesta");
				u.setEmail("juanjo@padel.com");
				u.setPassword(passwordEncoder.encode("1234"));

				// Le asignamos el rol de administrador
				Set<Rol> roles = new HashSet<>();
				roles.add(rolAdmin);
				u.setRoles(roles);

				usuarioRepository.save(u);
				System.out.println("--> Usuario ADMINISTRADOR de prueba creado: juanjo@padel.com / 1234");
			}
		};
	}
}
