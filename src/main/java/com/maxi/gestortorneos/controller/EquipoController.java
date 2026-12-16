package com.maxi.gestortorneos.controller;

import com.maxi.gestortorneos.dto.CrearEquipoRequest;
import com.maxi.gestortorneos.dto.EquipoResponse;
import com.maxi.gestortorneos.service.EquipoService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/equipos")
public class EquipoController {

    private final EquipoService equipoService;

    public EquipoController(EquipoService equipoService) {
        this.equipoService = equipoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipoResponse crear(
            @Valid @RequestBody CrearEquipoRequest peticion,
            @AuthenticationPrincipal Long capitanId) {

        return equipoService.crear(peticion.nombre(), peticion.tag(), capitanId);
    }

    @GetMapping
    public List<EquipoResponse> listar() {
        return equipoService.listar();
    }

    @GetMapping("/{id}")
    public EquipoResponse porId(@PathVariable Long id) {
        return equipoService.buscarPorId(id);
    }

    @GetMapping("/tag/{tag}")
    public EquipoResponse porTag(@PathVariable String tag) {
        return equipoService.buscarPorTag(tag);
    }

    @GetMapping("/mios")
    public List<EquipoResponse> mios(@AuthenticationPrincipal Long capitanId) {
        return equipoService.deCapitan(capitanId);
    }

    /** multipart/form-data: así es como un navegador envía archivos. El campo se llama "logo". */
    @PutMapping(value = "/{id}/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EquipoResponse subirLogo(@PathVariable Long id,
                                    @RequestParam("logo") MultipartFile logo,
                                    @AuthenticationPrincipal Long usuarioId) throws IOException {
        return equipoService.ponerLogo(id, logo.getBytes(), usuarioId);
    }

    /**
     * Siempre devuelve PNG (lo generamos nosotros). Caché de un año: la URL
     * lleva "?v=..." y cambia con cada logo nuevo, así que nunca se ve uno viejo.
     */
    @GetMapping("/{id}/logo")
    public ResponseEntity<byte[]> logo(@PathVariable Long id) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
                .body(equipoService.logo(id));
    }

    @DeleteMapping("/{id}/logo")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitarLogo(@PathVariable Long id, @AuthenticationPrincipal Long usuarioId) {
        equipoService.quitarLogo(id, usuarioId);
    }
}
