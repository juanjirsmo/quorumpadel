package com.juanjoselesta.quorumpadel.repository;

import com.juanjoselesta.quorumpadel.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Compnente de acceso a datos
@Repository
// Genera automaticamente los metodos CRUD
public interface RolRepository extends JpaRepository<Rol, Long> {

    // Método para buscar un rol por su nombre (ej: "ADMIN")
    Rol findByNombre(String nombre);
}
