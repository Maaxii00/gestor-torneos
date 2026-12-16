package com.maxi.gestortorneos.dto;

import com.maxi.gestortorneos.model.Posicion;
import com.maxi.gestortorneos.model.Region;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear o editar un jugador.
 * Reglas de Riot ID: nombre de 3 a 16 caracteres (sin '#') y tag de 3 a 5 letras o números.
 * \p{L} y \p{N} aceptan letras y números de cualquier alfabeto (hay tags como "MΛXΙ").
 */
public record JugadorRequest(
        @NotBlank @Size(max = 30) String nick,
        @NotNull Posicion posicion,
        @Size(min = 3, max = 16) @Pattern(regexp = "[^#]+", message = "no puede contener '#'") String riotNombre,
        @Pattern(regexp = "[\\p{L}\\p{N}]{3,5}", message = "debe tener entre 3 y 5 letras o números") String riotTag,
        @NotNull Region region,
        boolean aceptaEstadisticas
) {

    /** Las dos partes del Riot ID van juntas: o las dos o ninguna. */
    @AssertTrue(message = "El Riot ID necesita nombre y tag")
    public boolean isRiotIdCompleto() {
        return vacio(riotNombre) == vacio(riotTag);
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
