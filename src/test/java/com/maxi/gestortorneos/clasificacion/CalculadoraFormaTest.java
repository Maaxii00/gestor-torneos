package com.maxi.gestortorneos.clasificacion;

import com.maxi.gestortorneos.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.maxi.gestortorneos.clasificacion.ResultadoSerie.DERROTA;
import static com.maxi.gestortorneos.clasificacion.ResultadoSerie.VICTORIA;
import static org.assertj.core.api.Assertions.assertThat;

class CalculadoraFormaTest {

    private final CalculadoraForma calculadora = new CalculadoraForma();

    private Ronda ronda;
    private Equipo a;
    private Equipo b;
    private Equipo c;

    @BeforeEach
    void preparar() {
        Usuario usuario = new Usuario("org@test.com", "hash", "Organizador", Rol.USUARIO);
        a = equipo(1L, "Alfa", "ALF", usuario);
        b = equipo(2L, "Bravo", "BRA", usuario);
        c = equipo(3L, "Charlie", "CHA", usuario);

        Torneo torneo = new Torneo("Liga", FormatoTorneo.LIGA_CLASICA, usuario);
        Fase fase = new Fase(torneo, "Liguilla", TipoFase.LIGA, 1);
        ronda = new Ronda(fase, 1, "Jornada 1", 1);          // Bo1: una victoria cierra la serie
    }

    private Equipo equipo(Long id, String nombre, String tag, Usuario capitan) {
        Equipo equipo = new Equipo(nombre, tag, capitan);
        ReflectionTestUtils.setField(equipo, "id", id);
        return equipo;
    }

    private Serie ganadaPor(Equipo ganador, Equipo perdedor) {
        Serie serie = new Serie(ronda, ganador, perdedor);
        serie.registrarVictoriaDe(ganador);
        return serie;
    }

    @Test
    @DisplayName("La forma sigue el orden de las series: la más reciente, al final")
    void respetaElOrden() {
        Map<Long, List<ResultadoSerie>> forma = calculadora.calcular(List.of(
                ganadaPor(a, b),
                ganadaPor(c, a),
                ganadaPor(a, c)));

        assertThat(forma.get(a.getId())).containsExactly(VICTORIA, DERROTA, VICTORIA);
        assertThat(forma.get(b.getId())).containsExactly(DERROTA);
        assertThat(forma.get(c.getId())).containsExactly(VICTORIA, DERROTA);
    }

    @Test
    @DisplayName("Solo guarda las últimas 5 series")
    void soloLasUltimasCinco() {
        List<Serie> series = new ArrayList<>();
        series.add(ganadaPor(b, a));
        for (int i = 0; i < 5; i++) {
            series.add(ganadaPor(a, b));
        }

        assertThat(calculadora.calcular(series).get(a.getId()))
                .hasSize(CalculadoraForma.SERIES_EN_LA_FORMA)
                .containsOnly(VICTORIA);
    }

    @Test
    @DisplayName("Las series sin terminar no cuentan")
    void ignoraLasPendientes() {
        Serie pendiente = new Serie(ronda, a, b);

        Map<Long, List<ResultadoSerie>> forma = calculadora.calcular(List.of(ganadaPor(a, c), pendiente));

        assertThat(forma.get(a.getId())).containsExactly(VICTORIA);
        assertThat(forma).doesNotContainKey(b.getId());
    }
}