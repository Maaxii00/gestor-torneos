package com.maxi.gestortorneos.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import java.time.Duration;
import java.util.Optional;

/**
 * Crea, borra y lee la cookie que lleva el JWT.
 * Todo lo relacionado con la cookie está aquí para que las reglas
 * (HttpOnly, Secure, SameSite...) no se repitan en varios sitios.
 */
@Component
public class CookieDeSesion {

    public static final String NOMBRE = "token";

    private final Duration duracion;
    private final boolean segura;

    public CookieDeSesion(@Value("${jwt.expiracion-ms}") long expiracionMs,
                          @Value("${auth.cookie.segura:true}") boolean segura) {
        this.duracion = Duration.ofMillis(expiracionMs);
        this.segura = segura;
    }

    public ResponseCookie crear(String token) {
        return construir(token, duracion);
    }

    /** Misma cookie con duración 0: el navegador la borra en cuanto la recibe. */
    public ResponseCookie borrar() {
        return construir("", Duration.ZERO);
    }

    public Optional<String> leer(HttpServletRequest peticion) {
        return Optional.ofNullable(WebUtils.getCookie(peticion, NOMBRE))
                .map(Cookie::getValue)
                .filter(valor -> !valor.isBlank());
    }

    private ResponseCookie construir(String valor, Duration maxAge) {
        return ResponseCookie.from(NOMBRE, valor)
                .httpOnly(true)      // JavaScript no puede leerla: un XSS no puede robar el token
                .secure(segura)      // solo viaja por HTTPS (los navegadores lo permiten en localhost)
                .sameSite("Lax")     // no se envía en peticiones POST/PUT/DELETE que vengan de otras webs
                .path("/api")        // solo se manda a la API, no al resto de la web
                .maxAge(maxAge)
                .build();
    }
}
