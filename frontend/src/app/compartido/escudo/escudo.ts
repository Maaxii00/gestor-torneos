import { ChangeDetectionStrategy, Component, computed, effect, inject, input, signal } from '@angular/core';
import { TonoLogo } from '../../models/clasificacion';
import { TemaService } from '../../services/tema.service';

/**
 * Escudo de un equipo.
 * - Si el equipo ha subido logo, muestra el logo. Si el logo no contrasta con
 *   el tema actual (logo oscuro en tema oscuro o claro en claro), le pone
 *   detrás una placa del color contrario para que se vea.
 * - Si no hay logo (o no carga), dibuja un hexágono con el tag (SVG).
 */
@Component({
  selector: 'app-escudo',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (mostrarLogo()) {
      <img [src]="logoUrl()" [alt]="'Logo de ' + tag()" [width]="tamano()" [height]="tamano()"
           [class.con-placa]="necesitaPlaca()" loading="lazy" (error)="logoRoto.set(true)" />
    } @else {
      <svg viewBox="0 0 48 54" [attr.width]="tamano()" [attr.height]="tamano() * 54 / 48"
           role="img" [attr.aria-label]="'Escudo de ' + tag()">
        <polygon points="24,2 45,14 45,40 24,52 3,40 3,14" [class]="variante()" />
        <text x="24" y="34" text-anchor="middle" [attr.font-size]="tamanoTexto()" [class]="variante()">
          {{ tag() }}
        </text>
      </svg>
    }
  `,
  styles: `
    :host { display: inline-flex; flex-shrink: 0; }
    img { object-fit: contain; }

    /* La placa: el logo encoge un poco y queda sobre un cuadrado de esquinas cortadas */
    img.con-placa {
      padding: 12%;
      background: var(--placa-logo);
      clip-path: polygon(18% 0, 100% 0, 100% 82%, 82% 100%, 0 100%, 0 18%);
    }

    polygon { stroke-width: 3; }
    text { font-family: var(--fuente-titulos); }

    polygon.normal { fill: var(--superficie); stroke: var(--acento); }
    text.normal { fill: var(--acento); }

    polygon.oro { fill: var(--superficie); stroke: var(--oro); }
    text.oro { fill: var(--oro); }
  `,
})
export class Escudo {
  private readonly temaService = inject(TemaService);

  readonly tag = input.required<string>();
  readonly logoUrl = input<string | null>(null);
  readonly logoTono = input<TonoLogo | null>(null);
  readonly tamano = input(40);
  readonly variante = input<'normal' | 'oro'>('normal');

  /** Se pone a true si la imagen falla al cargar: entonces enseñamos el hexágono. */
  protected readonly logoRoto = signal(false);
  protected readonly mostrarLogo = computed(() => !!this.logoUrl() && !this.logoRoto());

  /** Logo oscuro sobre tema oscuro, o claro sobre tema claro: no se vería sin placa. */
  protected readonly necesitaPlaca = computed(() => {
    const tono = this.logoTono();
    const tema = this.temaService.tema();
    return (tono === 'OSCURO' && tema === 'oscuro') || (tono === 'CLARO' && tema === 'claro');
  });

  /** Los tags largos (4-5 letras) necesitan letra más pequeña para caber. */
  protected readonly tamanoTexto = computed(() => (this.tag().length <= 3 ? 19 : 15));

  constructor() {
    // Si cambia la URL (logo nuevo), le damos otra oportunidad aunque el anterior fallara.
    effect(() => {
      this.logoUrl();
      this.logoRoto.set(false);
    });
  }
}
