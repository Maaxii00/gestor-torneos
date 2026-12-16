package com.maxi.gestortorneos.logo;

import com.maxi.gestortorneos.exception.LogoInvalidoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProcesadorLogosTest {

    private final ProcesadorLogos procesador = new ProcesadorLogos();

    private static byte[] imagen(int ancho, int alto, String formato) throws IOException {
        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        ImageIO.write(imagen, formato, salida);
        return salida.toByteArray();
    }

    private static BufferedImage leer(byte[] png) throws IOException {
        return ImageIO.read(new ByteArrayInputStream(png));
    }

    @Test
    @DisplayName("Un PNG rectangular sale como PNG de 256x256")
    void pngSeNormaliza() throws IOException {
        BufferedImage resultado = leer(procesador.procesar(imagen(800, 400, "png")));

        assertThat(resultado.getWidth()).isEqualTo(ProcesadorLogos.LADO_FINAL);
        assertThat(resultado.getHeight()).isEqualTo(ProcesadorLogos.LADO_FINAL);
    }

    @Test
    @DisplayName("Un JPG también se acepta, pero se guarda convertido a PNG")
    void jpgSeConvierteAPng() throws IOException {
        byte[] resultado = procesador.procesar(imagen(100, 300, "jpg"));

        // Los PNG empiezan siempre por 0x89 'P' 'N' 'G'
        assertThat(new String(resultado, 1, 3, StandardCharsets.US_ASCII)).isEqualTo("PNG");
    }

    @Test
    @DisplayName("Un archivo que no es imagen se rechaza aunque se llame .png")
    void rechazaLoQueNoEsImagen() {
        byte[] falso = "MZ esto en realidad es un ejecutable".getBytes(StandardCharsets.UTF_8);

        assertThatThrownBy(() -> procesador.procesar(falso))
                .isInstanceOf(LogoInvalidoException.class)
                .hasMessageContaining("PNG o JPG");
    }

    @Test
    @DisplayName("Rechaza imágenes gigantes sin llegar a cargarlas en memoria")
    void rechazaDimensionesEnormes() throws IOException {
        byte[] enorme = imagen(5000, 10, "png");

        assertThatThrownBy(() -> procesador.procesar(enorme))
                .isInstanceOf(LogoInvalidoException.class)
                .hasMessageContaining("demasiado grande");
    }

    @Test
    @DisplayName("Una imagen corrupta da un error genérico, sin detalles internos")
    void rechazaImagenCorrupta() throws IOException {
        byte[] cortada = Arrays.copyOf(imagen(50, 50, "png"), 20);

        assertThatThrownBy(() -> procesador.procesar(cortada))
                .isInstanceOf(LogoInvalidoException.class)
                .hasMessage("No se ha podido leer la imagen");
    }

    @Test
    @DisplayName("Más de 1 MB se rechaza")
    void rechazaArchivosPesados() {
        byte[] pesado = new byte[ProcesadorLogos.TAMANO_MAXIMO_BYTES + 1];

        assertThatThrownBy(() -> procesador.procesar(pesado))
                .isInstanceOf(LogoInvalidoException.class)
                .hasMessageContaining("1 MB");
    }
}
