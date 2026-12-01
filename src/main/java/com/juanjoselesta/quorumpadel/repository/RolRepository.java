package com.juanjoselesta.quorumpadel.repository;

import com.juanjoselesta.quorumpadel.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Compnente de acceso a datos
@Repository
// Declaramos la interfaz RolRepository, la cual hereda de JPARepository, lo que
// nos permite utilizar los metodos del CRUD (ej: findBy)
public interface RolRepository extends JpaRepository<Rol, Long> {

    // Metodo para buscar un rol por su nombre (ej: "ADMIN")
    Rol findByNombre(String nombre);
}
