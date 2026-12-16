import { Injectable, effect, signal } from '@angular/core';

export type Tema = 'claro' | 'oscuro';
const CLAVE = 'tema';

/**
 * Tema de la web. Al arrancar usa el que haya elegido el usuario antes o,
 * si nunca eligió, el de su sistema (modo oscuro de Windows/iPhone).
 * Guardarlo en localStorage está bien: es una preferencia visual, no un secreto.
 */
@Injectable({ providedIn: 'root' })
export class TemaService {

  readonly tema = signal<Tema>(this.temaInicial());

  constructor() {
    // Cada vez que cambia el tema, se lo decimos al <html>: el CSS hace el resto.
    effect(() => {
      document.documentElement.dataset['tema'] = this.tema();
    });
  }

  alternar(): void {
    const nuevo: Tema = this.tema() === 'oscuro' ? 'claro' : 'oscuro';
    this.tema.set(nuevo);
    try {
      localStorage.setItem(CLAVE, nuevo);
    } catch {
      // Navegación privada o almacenamiento bloqueado: el tema funciona igual, solo no se recuerda.
    }
  }

  private temaInicial(): Tema {
    try {
      const guardado = localStorage.getItem(CLAVE);
      if (guardado === 'claro' || guardado === 'oscuro') {
        return guardado;
      }
    } catch {
      // Sin acceso a localStorage: seguimos con el del sistema
    }
    return window.matchMedia?.('(prefers-color-scheme: light)').matches ? 'claro' : 'oscuro';
  }
}
