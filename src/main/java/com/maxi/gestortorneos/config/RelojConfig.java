package com.maxi.gestortorneos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * El "reloj" de la aplicación como bean. En vez de llamar a Instant.now() a pelo,
 * los servicios piden la hora a este Clock: en los tests se cambia por uno fijo
 * y así se puede comprobar exactamente qué fecha se guardó.
 */
@Configuration
public class RelojConfig {

    @Bean
    public Clock reloj() {
        return Clock.systemUTC();
    }
}
