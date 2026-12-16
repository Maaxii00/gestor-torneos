package com.maxi.gestortorneos.security;

import com.maxi.gestortorneos.dto.UsuarioResponse;

/**
 * Lo que produce un login correcto: el token (que viajará en una cookie HttpOnly
 * y nunca en el cuerpo de la respuesta) y los datos del usuario (que sí van en el cuerpo).
 */
public record Sesion(String token, UsuarioResponse usuario) {
}
