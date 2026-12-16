package com.maxi.gestortorneos.dto;

import com.maxi.gestortorneos.clasificacion.FilaClasificacion;
import com.maxi.gestortorneos.clasificacion.ResultadoSerie;

import java.util.List;

public record FilaClasificacionResponse(
        int posicion,
        boolean empateSinResolver,
        EquipoResumen equipo,
        int seriesJugadas,
        int seriesGanadas,
        int seriesPerdidas,
        int partidasGanadas,
        int partidasPerdidas,
        int diferenciaDePartidas,
        List<ResultadoSerie> forma) {

    public static FilaClasificacionResponse desde(FilaClasificacion fila,
                                                  int posicion,
                                                  boolean empateSinResolver,
                                                  List<ResultadoSerie> forma) {
        return new FilaClasificacionResponse(
                posicion,
                empateSinResolver,
                EquipoResumen.desde(fila.equipo()),
                fila.seriesJugadas(),
                fila.seriesGanadas(),
                fila.seriesPerdidas(),
                fila.partidasGanadas(),
                fila.partidasPerdidas(),
                fila.diferenciaDePartidas(),
                forma);
    }
}