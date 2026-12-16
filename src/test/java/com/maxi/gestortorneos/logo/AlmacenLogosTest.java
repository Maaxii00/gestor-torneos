package com.maxi.gestortorneos.logo;

import com.maxi.gestortorneos.exception.RecursoNoEncontradoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AlmacenLogosTest {

    /** JUnit crea una carpeta temporal para cada test y la borra al terminar. */
    @TempDir
    Path carpeta;

    @Test
    @DisplayName("Guarda con un nombre aleatorio y se puede volver a leer")
    void guardaYLee() {
        AlmacenLogos almacen = new AlmacenLogos(carpeta.toString());
        byte[] contenido = {1, 2, 3};

        String nombre = almacen.guardar(contenido);

        assertThat(nombre).endsWith(".png").hasSize(40);
        assertThat(almacen.leer(nombre)).containsExactly(1, 2, 3);
    }

    @Test
    @DisplayName("No deja leer nada fuera de la carpeta de logos")
    void bloqueaRutasFuera() throws Exception {
        Files.writeString(carpeta.resolve("secreto.txt"), "contraseña");
        AlmacenLogos almacen = new AlmacenLogos(carpeta.resolve("logos").toString());

        assertThatThrownBy(() -> almacen.leer("../secreto.txt"))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @DisplayName("Borrar quita el archivo del disco")
    void borra() {
        AlmacenLogos almacen = new AlmacenLogos(carpeta.toString());
        String nombre = almacen.guardar(new byte[]{9});

        almacen.borrar(nombre);

        assertThat(carpeta.resolve(nombre)).doesNotExist();
    }
}
