import { TonoLogo } from './clasificacion';

export interface Equipo {
  id: number;
  nombre: string;
  tag: string;
  logoUrl: string | null;
  logoTono: TonoLogo | null;
  capitan: { id: number; nombre: string };
}