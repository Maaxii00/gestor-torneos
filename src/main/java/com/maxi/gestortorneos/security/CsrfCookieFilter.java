package com.maxi.gestortorneos.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Spring Security crea el token CSRF "con pereza": solo lo genera si alguien lo lee.
 * Este filtro lo lee en cada petición para que la cookie XSRF-TOKEN llegue siempre
 * al navegador, también en la primera visita, antes de hacer login.
 */
public class CsrfCookieFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest peticion,
                                    HttpServletResponse respuesta,
                                    FilterChain cadena) throws ServletException, IOException {
        CsrfToken csrfToken = (CsrfToken) peticion.getAttribute(CsrfToken.class.getName());
        if (csrfToken != null) {
            csrfToken.getToken();
        }
        cadena.doFilter(peticion, respuesta);
    }
}
