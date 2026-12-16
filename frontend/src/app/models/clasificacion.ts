export type TonoLogo = 'CLARO' | 'OSCURO';

export interface EquipoResumen {
  id: number;
  nombre: string;
  tag: string;
  /** null si el equipo no ha subido logo (se usa el escudo por defecto). */
  logoUrl: string | null;
  /** Si el logo es claro u oscuro: decide si necesita placa de contraste. */
  logoTono: TonoLogo | null;
}

export type ResultadoSerie = 'VICTORIA' | 'DERROTA';

export interface FilaClasificacion {
  posicion: number;
  empateSinResolver: boolean;
  equipo: EquipoResumen;
  seriesJugadas: number;
  seriesGanadas: number;
  seriesPerdidas: number;
  partidasGanadas: number;
  partidasPerdidas: number;
  diferenciaDePartidas: number;
  forma: ResultadoSerie[];
}