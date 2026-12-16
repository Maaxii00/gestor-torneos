import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

/**
 * Escudo por defecto de un equipo: un hexágono con el tag dentro.
 * Se dibuja en el navegador (SVG), así que no hay que guardar ninguna imagen
 * y siempre sigue la paleta de la web. Cuando un equipo suba su logo,
 * este componente mostrará el logo en su lugar.
 */
@Component({
  selector: 'app-escudo',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <svg viewBox="0 0 48 54" [attr.width]="tamano()" [attr.height]="tamano() * 54 / 48"
         role="img" [attr.aria-label]="'Escudo de ' + tag()">
      <polygon points="24,2 45,14 45,40 24,52 3,40 3,14" [class]="variante()" />
      <text x="24" y="34" text-anchor="middle" [attr.font-size]="tamanoTexto()" [class]="variante()">
        {{ tag() }}
      </text>
    </svg>
  `,
  styles: `
    :host { display: inline-flex; flex-shrink: 0; }
    polygon { stroke-width: 3; }
    text { font-family: var(--fuente-titulos); }

    polygon.normal { fill: var(--superficie); stroke: var(--acento); }
    text.normal { fill: var(--acento); }

    polygon.oro { fill: var(--superficie); stroke: var(--oro); }
    text.oro { fill: var(--oro); }
  `,
})
export class Escudo {
  readonly tag = input.required<string>();
  readonly tamano = input(40);
  readonly variante = input<'normal' | 'oro'>('normal');

  /** Los tags largos (4-5 letras) necesitan letra más pequeña para caber. */
  protected readonly tamanoTexto = computed(() => (this.tag().length <= 3 ? 19 : 15));
}
