export interface EquipoResumen {
  id: number;
  nombre: string;
  tag: string;
  /** null si el equipo no ha subido logo (se usa el escudo por defecto). */
  logoUrl: string | null;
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