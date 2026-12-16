package com.maxi.gestortorneos.dto;

import com.maxi.gestortorneos.model.Jugador;
import com.maxi.gestortorneos.model.Posicion;
import com.maxi.gestortorneos.model.Region;

public record JugadorResponse(
        Long id,
        String nick,
        Posicion posicion,
        String riotNombre,
        String riotTag,
        Region region,
        boolean aceptaEstadisticas) {

    public static JugadorResponse desde(Jugador jugador) {
        return new JugadorResponse(
                jugador.getId(),
                jugador.getNick(),
                jugador.getPosicion(),
                jugador.getRiotNombre(),
                jugador.getRiotTag(),
                jugador.getRegion(),
                jugador.aceptaEstadisticas());
    }
}
