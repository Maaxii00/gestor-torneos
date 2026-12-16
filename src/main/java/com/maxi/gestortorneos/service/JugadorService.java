package com.maxi.gestortorneos.service;

import com.maxi.gestortorneos.dto.JugadorRequest;
import com.maxi.gestortorneos.dto.JugadorResponse;
import com.maxi.gestortorneos.exception.ConflictoException;
import com.maxi.gestortorneos.exception.OperacionNoPermitidaException;
import com.maxi.gestortorneos.exception.RecursoNoEncontradoException;
import com.maxi.gestortorneos.model.Equipo;
import com.maxi.gestortorneos.model.Jugador;
import com.maxi.gestortorneos.repository.EquipoRepository;
import com.maxi.gestortorneos.repository.JugadorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class JugadorService {

    /** 5 titulares + hasta 5 suplentes. */
    public static final int MAXIMO_POR_EQUIPO = 10;

    private final JugadorRepository jugadorRepository;
    private final EquipoRepository equipoRepository;
    private final Clock reloj;

    public JugadorService(JugadorRepository jugadorRepository,
                          EquipoRepository equipoRepository,
                          Clock reloj) {
        this.jugadorRepository = jugadorRepository;
        this.equipoRepository = equipoRepository;
        this.reloj = reloj;
    }

    /** Plantilla ordenada por posición (Top, Jungla, Mid, ADC, Support, Suplentes) y, dentro, por antigüedad. */
    @Transactional(readOnly = true)
    public List<JugadorResponse> deEquipo(Long equipoId) {
        buscarEquipo(equipoId);
        return jugadorRepository.findByEquipoId(equipoId).stream()
                .sorted(Comparator.comparing(Jugador::getPosicion).thenComparing(Jugador::getId))
                .map(JugadorResponse::desde)
                .toList();
    }

    @Transactional
    public JugadorResponse agregar(Long equipoId, JugadorRequest datos, Long solicitanteId) {
        Equipo equipo = buscarComoCapitan(equipoId, solicitanteId);

        if (jugadorRepository.countByEquipoId(equipoId) >= MAXIMO_POR_EQUIPO) {
            throw new ConflictoException("La plantilla ya tiene " + MAXIMO_POR_EQUIPO + " jugadores");
        }
        String nick = datos.nick().trim();
        if (jugadorRepository.existsByEquipoIdAndNickIgnoreCase(equipoId, nick)) {
            throw new ConflictoException("Ya hay un jugador con el nick " + nick + " en este equipo");
        }

        Jugador jugador = new Jugador(equipo, nick, datos.posicion(),
                limpiar(datos.riotNombre()), limpiar(datos.riotTag()), datos.region());
        jugador.cambiarConsentimiento(datos.aceptaEstadisticas(), Instant.now(reloj));

        return JugadorResponse.desde(jugadorRepository.save(jugador));
    }

    @Transactional
    public JugadorResponse editar(Long equipoId, Long jugadorId, JugadorRequest datos, Long solicitanteId) {
        buscarComoCapitan(equipoId, solicitanteId);
        Jugador jugador = buscarJugador(equipoId, jugadorId);

        String nick = datos.nick().trim();
        if (jugadorRepository.existsByEquipoIdAndNickIgnoreCaseAndIdNot(equipoId, nick, jugadorId)) {
            throw new ConflictoException("Ya hay un jugador con el nick " + nick + " en este equipo");
        }

        jugador.actualizar(nick, datos.posicion(),
                limpiar(datos.riotNombre()), limpiar(datos.riotTag()), datos.region());
        jugador.cambiarConsentimiento(datos.aceptaEstadisticas(), Instant.now(reloj));
        return JugadorResponse.desde(jugador);
    }

    @Transactional
    public void quitar(Long equipoId, Long jugadorId, Long solicitanteId) {
        buscarComoCapitan(equipoId, solicitanteId);
        jugadorRepository.delete(buscarJugador(equipoId, jugadorId));
    }

    private Equipo buscarEquipo(Long equipoId) {
        return equipoRepository.findById(equipoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un equipo con id " + equipoId));
    }

    private Equipo buscarComoCapitan(Long equipoId, Long solicitanteId) {
        Equipo equipo = buscarEquipo(equipoId);
        if (!equipo.esCapitan(solicitanteId)) {
            throw new OperacionNoPermitidaException("Solo el capitán del equipo puede gestionar su plantilla");
        }
        return equipo;
    }

    private Jugador buscarJugador(Long equipoId, Long jugadorId) {
        return jugadorRepository.findByIdAndEquipoId(jugadorId, equipoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Ese jugador no está en este equipo"));
    }

    /** Quita espacios sobrantes y convierte "" en null (Riot ID vacío = sin Riot ID). */
    private static String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
