package com.maxi.gestortorneos.dto;

import com.maxi.gestortorneos.model.Posicion;
import com.maxi.gestortorneos.model.Region;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class JugadorRequestTest {

    private final Validator validador = Validation.buildDefaultValidatorFactory().getValidator();

    private Set<ConstraintViolation<JugadorRequest>> validar(String riotNombre, String riotTag) {
        return validador.validate(new JugadorRequest("Nick", Posicion.MID, riotNombre, riotTag, Region.EUW, false));
    }

    @Test
    @DisplayName("Riot ID con letras de otros alfabetos (MΛXΙ) es válido")
    void aceptaUnicode() {
        assertThat(validar("Jack Reacher", "MΛXΙ")).isEmpty();
    }

    @Test
    @DisplayName("Sin Riot ID también es válido")
    void riotIdOpcional() {
        assertThat(validar(null, null)).isEmpty();
    }

    @Test
    @DisplayName("Nombre sin tag (o al revés) no vale")
    void riotIdIncompleto() {
        assertThat(validar("Jack Reacher", null)).isNotEmpty();
        assertThat(validar(null, "EUW")).isNotEmpty();
    }

    @Test
    @DisplayName("El nombre no puede llevar '#' y el tag no puede tener símbolos")
    void caracteresProhibidos() {
        assertThat(validar("Jack#Reacher", "EUW")).isNotEmpty();
        assertThat(validar("Jack Reacher", "E-W")).isNotEmpty();
    }
}
