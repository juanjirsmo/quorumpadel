package com.juanjoselesta.quorumpadel.repository;

import com.juanjoselesta.quorumpadel.model.Usuario;
import com.juanjoselesta.quorumpadel.model.Voto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VotoRepository extends JpaRepository<Voto, Long> {
    // Metodo para buscar los votos de un dia
    List<Voto> findByDiaSemana(String diaSemana);

    boolean existsByUsuarioAndDiaSemana(Usuario usuario, String diaSemana);
}
