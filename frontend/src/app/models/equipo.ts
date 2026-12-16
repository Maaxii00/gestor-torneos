export interface Equipo {
  id: number;
  nombre: string;
  tag: string;
  logoUrl: string | null;
  capitan: { id: number; nombre: string };
}