package com.maxi.gestortorneos.controller;

import com.maxi.gestortorneos.dto.LoginRequest;
import com.maxi.gestortorneos.dto.UsuarioResponse;
import com.maxi.gestortorneos.security.CookieDeSesion;
import com.maxi.gestortorneos.security.Sesion;
import com.maxi.gestortorneos.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CookieDeSesion cookieDeSesion;

    public AuthController(AuthService authService, CookieDeSesion cookieDeSesion) {
        this.authService = authService;
        this.cookieDeSesion = cookieDeSesion;
    }

    /** El token va en la cookie (Set-Cookie). En el cuerpo solo van los datos del usuario. */
    @PostMapping("/login")
    public ResponseEntity<UsuarioResponse> login(@Valid @RequestBody LoginRequest peticion) {
        Sesion sesion = authService.login(peticion.email(), peticion.password());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookieDeSesion.crear(sesion.token()).toString())
                .body(sesion.usuario());
    }

    /** JavaScript no puede borrar una cookie HttpOnly: tiene que pedírselo al servidor. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookieDeSesion.borrar().toString())
                .build();
    }

    /** Como el front ya no puede leer el token, pregunta aquí quién es. */
    @GetMapping("/yo")
    public UsuarioResponse yo(@AuthenticationPrincipal Long usuarioId) {
        return authService.usuarioActual(usuarioId);
    }
}
