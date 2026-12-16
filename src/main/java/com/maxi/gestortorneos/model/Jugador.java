package com.maxi.gestortorneos.model;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Jugador de la plantilla de un equipo. No necesita cuenta en la web:
 * lo gestiona el capitán. Solo guardamos datos de juego (nada personal).
 */
@Entity
@Table(name = "jugadores",
        uniqueConstraints = @UniqueConstraint(columnNames = {"equipo_id", "nick"}))
public class Jugador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipo_id", nullable = false)
    private Equipo equipo;

    @Column(nullable = false, length = 30)
    private String nick;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Posicion posicion;

    /** Riot ID = riotNombre#riotTag. Opcional, pero si hay uno tiene que haber el otro. */
    @Column(name = "riot_nombre", length = 16)
    private String riotNombre;

    @Column(name = "riot_tag", length = 5)
    private String riotTag;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 5)
    private Region region;

    /**
     * Fecha en la que se aceptó publicar sus estadísticas, o null si no ha aceptado.
     * Guardamos el CUÁNDO y no solo un sí/no: si alguien pregunta, se puede demostrar.
     */
    @Column(name = "consentimiento_estadisticas_en")
    private Instant consentimientoEstadisticasEn;

    protected Jugador() {}

    public Jugador(Equipo equipo, String nick, Posicion posicion,
                   String riotNombre, String riotTag, Region region) {
        this.equipo = equipo;
        actualizar(nick, posicion, riotNombre, riotTag, region);
    }

    public void actualizar(String nick, Posicion posicion, String riotNombre, String riotTag, Region region) {
        this.nick = nick;
        this.posicion = posicion;
        this.riotNombre = riotNombre;
        this.riotTag = riotTag;
        this.region = region;
    }

    /** Aceptar dos veces no cambia la fecha original; retirar el consentimiento la borra. */
    public void cambiarConsentimiento(boolean acepta, Instant ahora) {
        if (acepta && consentimientoEstadisticasEn == null) {
            consentimientoEstadisticasEn = ahora;
        } else if (!acepta) {
            consentimientoEstadisticasEn = null;
        }
    }

    public boolean aceptaEstadisticas() {
        return consentimientoEstadisticasEn != null;
    }

    public Long getId() { return id; }
    public Equipo getEquipo() { return equipo; }
    public String getNick() { return nick; }
    public Posicion getPosicion() { return posicion; }
    public String getRiotNombre() { return riotNombre; }
    public String getRiotTag() { return riotTag; }
    public Region getRegion() { return region; }
    public Instant getConsentimientoEstadisticasEn() { return consentimientoEstadisticasEn; }
}
