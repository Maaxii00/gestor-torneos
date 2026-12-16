package com.maxi.gestortorneos.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/**
 * Ya no hay esquema "bearerAuth": la sesión va en una cookie.
 * Haz login desde Swagger (POST /api/auth/login) y el navegador
 * enviará la cookie sola en las siguientes peticiones.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Gestor de Torneos API",
                version = "1.0",
                description = "API REST para gestionar torneos y ligas de League of Legends"
        )
)
public class OpenApiConfig {
}
