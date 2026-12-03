package com.juanjoselesta.quorumpadel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
// Activamos seguridad web por defecto de SpringSecurity
@EnableWebSecurity

// Habilitamos seguridad de anotaciones dentro de las clases y metodos
// (@PreAuthorize)
// Con SpringSecurity, evaluaremos estas anotaciones
@EnableMethodSecurity
public class SecurityConfig {

    // Definimos un @Bean tipo passwordEncoder para cifrar las contrasenas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Definimos un filtro de seguridad HTTP para interceptar las peticiones
    // entrantes y regular los permisos de acceso
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        // Establecemos URL´s de acceso libre
                        .requestMatchers("/", "/css/**", "/login", "/registro", "/error").permitAll()
                        // Establecemos la obligatoriedad del rol de administrador para la ruta
                        // /admin/**
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        // Para cualquier otra ruta establecemos que sea necesario que el usuario haya
                        // iniciado sesion
                        .anyRequest().authenticated())

                // Configuracion del formulario de loggin
                .formLogin(form -> form
                        .loginPage("/login")
                        // Indicamos a donde redirigir el usuario si el loggin es correcto
                        .defaultSuccessUrl("/", true)
                        // Permitimos que el formulario de loggin sea visible para todo el mundo
                        .permitAll())

                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll())

                .rememberMe(rm -> rm
                        .key("quorumpadel-clave-secreta")
                        .tokenValiditySeconds(1209600))

                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/accessError"));

        // Crea el objeto de seguridad que utilizara SpringBoot
        return http.build();
    }
}
