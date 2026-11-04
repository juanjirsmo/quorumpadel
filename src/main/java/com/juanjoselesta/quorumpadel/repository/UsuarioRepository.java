package com.juanjoselesta.quorumpadel.repository;

import com.juanjoselesta.quorumpadel.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Buscamos usuario por su email
    Usuario findByEmail(String email);
}