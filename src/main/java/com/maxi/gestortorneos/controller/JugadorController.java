package com.maxi.gestortorneos.controller;

import com.maxi.gestortorneos.dto.JugadorRequest;
import com.maxi.gestortorneos.dto.JugadorResponse;
import com.maxi.gestortorneos.service.JugadorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipos/{equipoId}/jugadores")
public class JugadorController {

    private final JugadorService jugadorService;

    public JugadorController(JugadorService jugadorService) {
        this.jugadorService = jugadorService;
    }

    @GetMapping
    public List<JugadorResponse> plantilla(@PathVariable Long equipoId) {
        return jugadorService.deEquipo(equipoId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JugadorResponse agregar(@PathVariable Long equipoId,
                                  @Valid @RequestBody JugadorRequest datos,
                                  @AuthenticationPrincipal Long usuarioId) {
        return jugadorService.agregar(equipoId, datos, usuarioId);
    }

    @PutMapping("/{jugadorId}")
    public JugadorResponse editar(@PathVariable Long equipoId,
                                  @PathVariable Long jugadorId,
                                  @Valid @RequestBody JugadorRequest datos,
                                  @AuthenticationPrincipal Long usuarioId) {
        return jugadorService.editar(equipoId, jugadorId, datos, usuarioId);
    }

    @DeleteMapping("/{jugadorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitar(@PathVariable Long equipoId,
                       @PathVariable Long jugadorId,
                       @AuthenticationPrincipal Long usuarioId) {
        jugadorService.quitar(equipoId, jugadorId, usuarioId);
    }
}
