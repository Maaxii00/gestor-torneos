package com.maxi.gestortorneos.logo;

/** Resultado de procesar un logo: el PNG limpio y su tono. */
public record LogoProcesado(byte[] png, TonoLogo tono) {
}
