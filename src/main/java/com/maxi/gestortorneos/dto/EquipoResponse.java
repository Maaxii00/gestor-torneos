package com.maxi.gestortorneos.dto;

import com.maxi.gestortorneos.logo.TonoLogo;
import com.maxi.gestortorneos.model.Equipo;

public record EquipoResponse(Long id, String nombre, String tag, String logoUrl, TonoLogo logoTono,
                             UsuarioResumen capitan) {

    public static EquipoResponse desde(Equipo equipo) {
        return new EquipoResponse(
                equipo.getId(),
                equipo.getNombre(),
                equipo.getTag(),
                EquipoResumen.urlDelLogo(equipo),
                equipo.getLogoTono(),
                UsuarioResumen.desde(equipo.getCapitan())
        );
    }
}
