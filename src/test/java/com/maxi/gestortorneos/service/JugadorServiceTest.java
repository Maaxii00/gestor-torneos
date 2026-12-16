package com.maxi.gestortorneos.service;

import com.maxi.gestortorneos.dto.JugadorRequest;
import com.maxi.gestortorneos.dto.JugadorResponse;
import com.maxi.gestortorneos.exception.ConflictoException;
import com.maxi.gestortorneos.exception.OperacionNoPermitidaException;
import com.maxi.gestortorneos.exception.RecursoNoEncontradoException;
import com.maxi.gestortorneos.model.*;
import com.maxi.gestortorneos.repository.EquipoRepository;
import com.maxi.gestortorneos.repository.JugadorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JugadorServiceTest {

    private static final Long CAPITAN_ID = 1L;
    private static final Long OTRO_USUARIO_ID = 2L;
    private static final Long EQUIPO_ID = 10L;
    private static final Instant AHORA = Instant.parse("2026-12-16T12:00:00Z");

    @Mock private JugadorRepository jugadorRepository;
    @Mock private EquipoRepository equipoRepository;

    private JugadorService service;
    private Equipo equipo;

    @BeforeEach
    void preparar() {
        // Reloj fijo: "ahora" siempre es la misma fecha, así podemos comprobar qué se guarda
        service = new JugadorService(jugadorRepository, equipoRepository, Clock.fixed(AHORA, ZoneOffset.UTC));

        Usuario capitan = new Usuario("cap@test.com", "hash", "Capitán", Rol.USUARIO);
        ReflectionTestUtils.setField(capitan, "id", CAPITAN_ID);
        equipo = new Equipo("Void Lynx", "VL", capitan);
        ReflectionTestUtils.setField(equipo, "id", EQUIPO_ID);

        when(equipoRepository.findById(EQUIPO_ID)).thenReturn(Optional.of(equipo));
    }

    private static JugadorRequest peticion(String nick, boolean acepta) {
        return new JugadorRequest(nick, Posicion.ADC, "Jack Reacher", "MΛXΙ", Region.EUW, acepta);
    }

    private Jugador jugador(Long id, String nick, Posicion posicion) {
        Jugador jugador = new Jugador(equipo, nick, posicion, null, null, Region.EUW);
        ReflectionTestUtils.setField(jugador, "id", id);
        return jugador;
    }

    @Test
    @DisplayName("El capitán añade un jugador que acepta las estadísticas: se guarda la fecha del consentimiento")
    void capitanAgregaJugador() {
        when(jugadorRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        JugadorResponse respuesta = service.agregar(EQUIPO_ID, peticion("  Maaxii10 ", true), CAPITAN_ID);

        assertThat(respuesta.nick()).isEqualTo("Maaxii10");   // sin los espacios
        assertThat(respuesta.riotTag()).isEqualTo("MΛXΙ");
        assertThat(respuesta.aceptaEstadisticas()).isTrue();
        verify(jugadorRepository).save(argThat(j -> AHORA.equals(j.getConsentimientoEstadisticasEn())));
    }

    @Test
    @DisplayName("Sin consentimiento no se guarda ninguna fecha")
    void sinConsentimiento() {
        when(jugadorRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        JugadorResponse respuesta = service.agregar(EQUIPO_ID, peticion("Maaxii10", false), CAPITAN_ID);

        assertThat(respuesta.aceptaEstadisticas()).isFalse();
    }

    @Test
    @DisplayName("Quien no es el capitán no puede tocar la plantilla")
    void otroUsuarioNoPuede() {
        assertThatThrownBy(() -> service.agregar(EQUIPO_ID, peticion("Maaxii10", true), OTRO_USUARIO_ID))
                .isInstanceOf(OperacionNoPermitidaException.class);

        verify(jugadorRepository, never()).save(any());
    }

    @Test
    @DisplayName("No se pueden pasar de 10 jugadores")
    void maximoDeJugadores() {
        when(jugadorRepository.countByEquipoId(EQUIPO_ID)).thenReturn((long) JugadorService.MAXIMO_POR_EQUIPO);

        assertThatThrownBy(() -> service.agregar(EQUIPO_ID, peticion("Maaxii10", true), CAPITAN_ID))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    @DisplayName("Dos jugadores del mismo equipo no pueden tener el mismo nick")
    void nickRepetido() {
        when(jugadorRepository.existsByEquipoIdAndNickIgnoreCase(EQUIPO_ID, "Maaxii10")).thenReturn(true);

        assertThatThrownBy(() -> service.agregar(EQUIPO_ID, peticion("Maaxii10", true), CAPITAN_ID))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("Maaxii10");
    }

    @Test
    @DisplayName("Retirar el consentimiento borra la fecha")
    void retirarConsentimiento() {
        Jugador existente = jugador(5L, "Maaxii10", Posicion.ADC);
        existente.cambiarConsentimiento(true, AHORA.minusSeconds(3600));
        when(jugadorRepository.findByIdAndEquipoId(5L, EQUIPO_ID)).thenReturn(Optional.of(existente));

        service.editar(EQUIPO_ID, 5L, peticion("Maaxii10", false), CAPITAN_ID);

        assertThat(existente.getConsentimientoEstadisticasEn()).isNull();
    }

    @Test
    @DisplayName("Un jugador de otro equipo no se puede editar desde este (404)")
    void jugadorDeOtroEquipo() {
        when(jugadorRepository.findByIdAndEquipoId(99L, EQUIPO_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.editar(EQUIPO_ID, 99L, peticion("Otro", true), CAPITAN_ID))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @DisplayName("La plantilla sale ordenada por posición: Top, Jungla, Mid, ADC, Support y suplentes")
    void plantillaOrdenada() {
        when(jugadorRepository.findByEquipoId(EQUIPO_ID)).thenReturn(List.of(
                jugador(1L, "Suple", Posicion.SUPLENTE),
                jugador(2L, "Tirador", Posicion.ADC),
                jugador(3L, "Toplaner", Posicion.TOP)));

        assertThat(service.deEquipo(EQUIPO_ID))
                .extracting(JugadorResponse::nick)
                .containsExactly("Toplaner", "Tirador", "Suple");
    }
}
