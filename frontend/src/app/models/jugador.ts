export type Posicion = 'TOP' | 'JUNGLA' | 'MID' | 'ADC' | 'SUPPORT' | 'SUPLENTE';
export type Region = 'EUW' | 'EUNE' | 'NA' | 'KR' | 'BR' | 'LAN' | 'LAS' | 'OCE' | 'TR' | 'JP';

export const POSICIONES: Posicion[] = ['TOP', 'JUNGLA', 'MID', 'ADC', 'SUPPORT', 'SUPLENTE'];
export const REGIONES: Region[] = ['EUW', 'EUNE', 'NA', 'KR', 'BR', 'LAN', 'LAS', 'OCE', 'TR', 'JP'];

export interface Jugador {
  id: number;
  nick: string;
  posicion: Posicion;
  riotNombre: string | null;
  riotTag: string | null;
  region: Region;
  aceptaEstadisticas: boolean;
}

export interface JugadorRequest {
  nick: string;
  posicion: Posicion;
  riotNombre: string | null;
  riotTag: string | null;
  region: Region;
  aceptaEstadisticas: boolean;
}
