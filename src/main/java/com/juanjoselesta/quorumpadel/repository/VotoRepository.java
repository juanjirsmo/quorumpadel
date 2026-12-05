package com.juanjoselesta.quorumpadel.repository;

import com.juanjoselesta.quorumpadel.model.Usuario;
import com.juanjoselesta.quorumpadel.model.Voto;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VotoRepository extends JpaRepository<Voto, Long> {
    // Metodo para buscar los votos de un dia
    List<Voto> findByDiaSemanaOrderByCreatedAtAsc(String diaSemana);

    boolean existsByUsuarioAndDiaSemana(Usuario usuario, String diaSemana);

    // Metodo para eliminar los votos de dias pasados
    @Transactional
    void deleteByDiaSemanaBefore(String fechaLimite);

    // Metodo para eliminar todos los votos de un usuario (borrado en cascada)
    @Transactional
    void deleteByUsuario(Usuario usuario);
}
