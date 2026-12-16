package com.maxi.gestortorneos.logo;

import com.maxi.gestortorneos.exception.LogoInvalidoException;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

/**
 * Convierte lo que sube el usuario en un logo "limpio":
 *  1. Comprueba tamaño y tipo REAL del archivo (sus primeros bytes, no la extensión).
 *  2. Rechaza imágenes con dimensiones absurdas ANTES de cargarlas en memoria.
 *  3. Dibuja los píxeles en una imagen nueva de 256x256 y la guarda como PNG.
 * Del archivo original solo sobreviven los píxeles: metadatos o cualquier cosa
 * escondida dentro se pierden por el camino.
 */
@Component
public class ProcesadorLogos {

    public static final int TAMANO_MAXIMO_BYTES = 1024 * 1024;   // 1 MB
    public static final int LADO_FINAL = 256;
    static final int LADO_MAXIMO_ORIGINAL = 4096;

    private static final byte[] FIRMA_PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] FIRMA_JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};

    public byte[] procesar(byte[] archivo) {
        if (archivo == null || archivo.length == 0) {
            throw new LogoInvalidoException("El archivo está vacío");
        }
        if (archivo.length > TAMANO_MAXIMO_BYTES) {
            throw new LogoInvalidoException("El logo no puede pesar más de 1 MB");
        }
        if (!empiezaPor(archivo, FIRMA_PNG) && !empiezaPor(archivo, FIRMA_JPG)) {
            throw new LogoInvalidoException("El logo tiene que ser una imagen PNG o JPG");
        }

        BufferedImage original = leerConLimiteDeDimensiones(archivo);
        BufferedImage limpia = redimensionar(original);
        return aPng(limpia);
    }

    private boolean empiezaPor(byte[] datos, byte[] firma) {
        if (datos.length < firma.length) {
            return false;
        }
        for (int i = 0; i < firma.length; i++) {
            if (datos[i] != firma[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Un PNG de 1 MB puede decir que mide 30000x30000: al abrirlo ocuparía
     * gigas de memoria ("bomba de descompresión"). Por eso leemos primero
     * SOLO la cabecera con las dimensiones y, si son razonables, la imagen.
     */
    private BufferedImage leerConLimiteDeDimensiones(byte[] archivo) {
        try (ImageInputStream entrada = ImageIO.createImageInputStream(new ByteArrayInputStream(archivo))) {
            Iterator<ImageReader> lectores = ImageIO.getImageReaders(entrada);
            if (!lectores.hasNext()) {
                throw new LogoInvalidoException("No se ha podido leer la imagen");
            }
            ImageReader lector = lectores.next();
            try {
                lector.setInput(entrada, true, true);
                int ancho = lector.getWidth(0);
                int alto = lector.getHeight(0);
                if (ancho > LADO_MAXIMO_ORIGINAL || alto > LADO_MAXIMO_ORIGINAL) {
                    throw new LogoInvalidoException("La imagen es demasiado grande (máximo 4096x4096 píxeles)");
                }
                return lector.read(0);
            } finally {
                lector.dispose();
            }
        } catch (IOException | RuntimeException e) {
            if (e instanceof LogoInvalidoException propia) {
                throw propia;
            }
            // Imagen corrupta o con trampa: no damos detalles del fallo interno
            throw new LogoInvalidoException("No se ha podido leer la imagen");
        }
    }

    /** Encaja la imagen en un cuadrado de 256x256 sin deformarla, centrada y con fondo transparente. */
    private BufferedImage redimensionar(BufferedImage original) {
        double escala = Math.min(
                (double) LADO_FINAL / original.getWidth(),
                (double) LADO_FINAL / original.getHeight());
        int ancho = Math.max(1, (int) Math.round(original.getWidth() * escala));
        int alto = Math.max(1, (int) Math.round(original.getHeight() * escala));

        BufferedImage destino = new BufferedImage(LADO_FINAL, LADO_FINAL, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = destino.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawImage(original, (LADO_FINAL - ancho) / 2, (LADO_FINAL - alto) / 2, ancho, alto, null);
        } finally {
            g.dispose();
        }
        return destino;
    }

    private byte[] aPng(BufferedImage imagen) {
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            ImageIO.write(imagen, "png", salida);
            return salida.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar el PNG", e);
        }
    }
}
