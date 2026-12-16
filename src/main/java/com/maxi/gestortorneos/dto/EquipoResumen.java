package com.maxi.gestortorneos.dto;

import com.maxi.gestortorneos.logo.TonoLogo;
import com.maxi.gestortorneos.model.Equipo;

public record EquipoResumen(Long id, String nombre, String tag, String logoUrl, TonoLogo logoTono) {

    public static EquipoResumen desde(Equipo equipo) {
        return new EquipoResumen(
                equipo.getId(),
                equipo.getNombre(),
                equipo.getTag(),
                urlDelLogo(equipo),
                equipo.getLogoTono()
        );
    }

    /**
     * URL del logo, o null si el equipo usa el escudo por defecto.
     * El "?v=" cambia cada vez que se sube un logo nuevo: así el navegador
     * puede guardarlo en caché para siempre y aun así ver el cambio al momento.
     */
    static String urlDelLogo(Equipo equipo) {
        if (equipo.getLogo() == null) {
            return null;
        }
        return "/api/equipos/" + equipo.getId() + "/logo?v=" + equipo.getLogo().substring(0, 8);
    }
}
