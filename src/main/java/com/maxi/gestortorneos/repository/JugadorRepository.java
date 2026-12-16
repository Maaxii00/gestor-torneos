package com.maxi.gestortorneos.repository;

import com.maxi.gestortorneos.model.Jugador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JugadorRepository extends JpaRepository<Jugador, Long> {

    List<Jugador> findByEquipoId(Long equipoId);

    /** Buscar por id Y equipo: así nadie puede tocar un jugador de otro equipo cambiando la URL. */
    Optional<Jugador> findByIdAndEquipoId(Long id, Long equipoId);

    long countByEquipoId(Long equipoId);

    boolean existsByEquipoIdAndNickIgnoreCase(Long equipoId, String nick);

    boolean existsByEquipoIdAndNickIgnoreCaseAndIdNot(Long equipoId, String nick, Long id);
}
