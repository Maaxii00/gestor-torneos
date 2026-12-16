package com.maxi.gestortorneos.logo;

import com.maxi.gestortorneos.exception.RecursoNoEncontradoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Guarda los logos (ya procesados) en una carpeta del servidor.
 * El nombre de cada archivo lo inventamos nosotros (UUID): el usuario nunca
 * decide una ruta, así que no puede escribir ni leer fuera de la carpeta.
 */
@Component
public class AlmacenLogos {

    private static final Pattern NOMBRE_VALIDO =
            Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.png");

    private final Path carpeta;

    public AlmacenLogos(@Value("${logos.directorio:./datos/logos}") String directorio) {
        this.carpeta = Path.of(directorio).toAbsolutePath().normalize();
    }

    /** @return el nombre con el que se ha guardado */
    public String guardar(byte[] png) {
        String nombre = UUID.randomUUID() + ".png";
        try {
            Files.createDirectories(carpeta);
            Files.write(carpeta.resolve(nombre), png);
            return nombre;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar el logo", e);
        }
    }

    public byte[] leer(String nombre) {
        Path archivo = ruta(nombre);
        try {
            return Files.readAllBytes(archivo);
        } catch (IOException e) {
            throw new RecursoNoEncontradoException("El logo no existe");
        }
    }

    public void borrar(String nombre) {
        try {
            Files.deleteIfExists(ruta(nombre));
        } catch (IOException e) {
            // Si no se puede borrar, queda un archivo huérfano: no es motivo para fallar la petición
        }
    }

    /**
     * Doble cinturón de seguridad: aunque los nombres los generamos nosotros,
     * comprobamos el formato antes de tocar el disco, por si alguna vez llegara
     * algo como "../../application.properties".
     */
    private Path ruta(String nombre) {
        if (nombre == null || !NOMBRE_VALIDO.matcher(nombre).matches()) {
            throw new RecursoNoEncontradoException("El logo no existe");
        }
        return carpeta.resolve(nombre);
    }
}
