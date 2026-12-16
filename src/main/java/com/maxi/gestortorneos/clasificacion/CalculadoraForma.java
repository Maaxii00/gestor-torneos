package com.maxi.gestortorneos.clasificacion;

import com.maxi.gestortorneos.model.EstadoSerie;
import com.maxi.gestortorneos.model.Serie;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
public class CalculadoraForma {

    public static final int SERIES_EN_LA_FORMA = 5;

    /**
     * @param seriesEnOrden series del torneo YA ORDENADAS cronológicamente
     *                      (fase, jornada). El orden de la lista es el orden de la forma.
     * @return para cada id de equipo, sus últimos resultados. Un equipo sin series
     *         jugadas no aparece en el mapa.
     */
    public Map<Long, List<ResultadoSerie>> calcular(List<Serie> seriesEnOrden) {
        Map<Long, List<ResultadoSerie>> historial = new HashMap<>();

        for (Serie serie : seriesEnOrden) {
            if (serie.getEstado() != EstadoSerie.FINALIZADA) {
                continue;
            }
            Long ganadorId = serie.getGanador().getId();
            anotar(historial, serie.getEquipoA().getId(), ganadorId);
            anotar(historial, serie.getEquipoB().getId(), ganadorId);
        }

        Map<Long, List<ResultadoSerie>> forma = new HashMap<>();
        historial.forEach((equipoId, resultados) -> {
            int desde = Math.max(0, resultados.size() - SERIES_EN_LA_FORMA);
            forma.put(equipoId, List.copyOf(resultados.subList(desde, resultados.size())));
        });
        return forma;
    }

    private void anotar(Map<Long, List<ResultadoSerie>> historial, Long equipoId, Long ganadorId) {
        ResultadoSerie resultado = equipoId.equals(ganadorId) ? ResultadoSerie.VICTORIA : ResultadoSerie.DERROTA;
        historial.computeIfAbsent(equipoId, id -> new ArrayList<>()).add(resultado);
    }
}