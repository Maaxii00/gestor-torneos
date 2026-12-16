import { Jugador } from '../models/jugador';

/**
 * Enlace al perfil de OP.GG. No usa ninguna API: OP.GG construye sus URLs
 * con la región y el Riot ID ("Nombre-TAG").
 * encodeURIComponent convierte espacios y letras raras (Λ, Ι...) en algo válido
 * dentro de una URL, y evita que un nombre con "/" o "?" rompa el enlace.
 */
export function urlOpgg(jugador: Pick<Jugador, 'riotNombre' | 'riotTag' | 'region'>): string | null {
  if (!jugador.riotNombre || !jugador.riotTag) {
    return null;
  }
  const riotId = encodeURIComponent(`${jugador.riotNombre}-${jugador.riotTag}`);
  return `https://op.gg/es/lol/summoners/${jugador.region.toLowerCase()}/${riotId}`;
}
