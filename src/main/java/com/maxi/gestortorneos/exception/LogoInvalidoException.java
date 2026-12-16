package com.maxi.gestortorneos.exception;

/** El archivo subido como logo no es una imagen aceptable. Se responde con 400. */
public class LogoInvalidoException extends RuntimeException {
    public LogoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
