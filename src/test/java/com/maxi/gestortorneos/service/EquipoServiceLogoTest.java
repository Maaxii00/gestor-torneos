package com.maxi.gestortorneos.service;

import com.maxi.gestortorneos.dto.EquipoResponse;
import com.maxi.gestortorneos.exception.LogoInvalidoException;
import com.maxi.gestortorneos.exception.OperacionNoPermitidaException;
import com.maxi.gestortorneos.logo.AlmacenLogos;
import com.maxi.gestortorneos.logo.LogoProcesado;
import com.maxi.gestortorneos.logo.TonoLogo;
import com.maxi.gestortorneos.logo.ProcesadorLogos;
import com.maxi.gestortorneos.model.Equipo;
import com.maxi.gestortorneos.model.Rol;
import com.maxi.gestortorneos.model.Usuario;
import com.maxi.gestortorneos.repository.EquipoRepository;
import com.maxi.gestortorneos.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipoServiceLogoTest {

    private static final Long CAPITAN_ID = 1L;
    private static final Long OTRO_USUARIO_ID = 2L;
    private static final Long EQUIPO_ID = 10L;
    private static final byte[] ARCHIVO = {1, 2, 3};
    private static final byte[] PNG_LIMPIO = {4, 5, 6};

    @Mock private EquipoRepository equipoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private ProcesadorLogos procesadorLogos;
    @Mock private AlmacenLogos almacenLogos;

    private EquipoService service;
    private Equipo equipo;

    @BeforeEach
    void preparar() {
        service = new EquipoService(equipoRepository, usuarioRepository, procesadorLogos, almacenLogos);

        Usuario capitan = new Usuario("cap@test.com", "hash", "Capitán", Rol.USUARIO);
        ReflectionTestUtils.setField(capitan, "id", CAPITAN_ID);
        equipo = new Equipo("Void Lynx", "VL", capitan);
        ReflectionTestUtils.setField(equipo, "id", EQUIPO_ID);

        when(equipoRepository.findById(EQUIPO_ID)).thenReturn(Optional.of(equipo));
    }

    @Test
    @DisplayName("El capitán sube un logo: se procesa, se guarda y la respuesta trae su URL")
    void capitanSubeLogo() {
        when(procesadorLogos.procesar(ARCHIVO)).thenReturn(new LogoProcesado(PNG_LIMPIO, TonoLogo.OSCURO));
        when(almacenLogos.guardar(PNG_LIMPIO)).thenReturn("aaaaaaaa-0000-0000-0000-000000000000.png");

        EquipoResponse respuesta = service.ponerLogo(EQUIPO_ID, ARCHIVO, CAPITAN_ID);

        assertThat(equipo.getLogo()).isEqualTo("aaaaaaaa-0000-0000-0000-000000000000.png");
        assertThat(respuesta.logoUrl()).isEqualTo("/api/equipos/10/logo?v=aaaaaaaa");
        assertThat(respuesta.logoTono()).isEqualTo(TonoLogo.OSCURO);
        verify(almacenLogos, never()).borrar(any());
    }

    @Test
    @DisplayName("Alguien que no es el capitán no puede tocar el logo, ni siquiera se procesa la imagen")
    void otroUsuarioNoPuede() {
        assertThatThrownBy(() -> service.ponerLogo(EQUIPO_ID, ARCHIVO, OTRO_USUARIO_ID))
                .isInstanceOf(OperacionNoPermitidaException.class);

        verify(procesadorLogos, never()).procesar(any());
        verify(almacenLogos, never()).guardar(any());
    }

    @Test
    @DisplayName("Al cambiar el logo, el viejo se borra DESPUÉS de guardar el nuevo")
    void reemplazaYBorraElAnterior() {
        equipo.ponerLogo("viejo.png", TonoLogo.CLARO);
        when(procesadorLogos.procesar(ARCHIVO)).thenReturn(new LogoProcesado(PNG_LIMPIO, TonoLogo.OSCURO));
        when(almacenLogos.guardar(PNG_LIMPIO)).thenReturn("nuevo.png");

        service.ponerLogo(EQUIPO_ID, ARCHIVO, CAPITAN_ID);

        InOrder orden = inOrder(almacenLogos);
        orden.verify(almacenLogos).guardar(PNG_LIMPIO);
        orden.verify(almacenLogos).borrar("viejo.png");
        assertThat(equipo.getLogo()).isEqualTo("nuevo.png");
    }

    @Test
    @DisplayName("Si la imagen no vale, el logo anterior se queda como estaba")
    void imagenInvalidaNoTocaNada() {
        equipo.ponerLogo("viejo.png", TonoLogo.CLARO);
        when(procesadorLogos.procesar(ARCHIVO)).thenThrow(new LogoInvalidoException("no vale"));

        assertThatThrownBy(() -> service.ponerLogo(EQUIPO_ID, ARCHIVO, CAPITAN_ID))
                .isInstanceOf(LogoInvalidoException.class);

        assertThat(equipo.getLogo()).isEqualTo("viejo.png");
        verifyNoInteractions(almacenLogos);
    }

    @Test
    @DisplayName("Quitar el logo vuelve al escudo por defecto y borra el archivo")
    void quitarLogo() {
        equipo.ponerLogo("viejo.png", TonoLogo.CLARO);

        service.quitarLogo(EQUIPO_ID, CAPITAN_ID);

        assertThat(equipo.getLogo()).isNull();
        assertThat(equipo.getLogoTono()).isNull();
        verify(almacenLogos).borrar("viejo.png");
    }
}
