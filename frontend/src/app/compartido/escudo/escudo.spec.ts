import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Escudo } from './escudo';

describe('Escudo', () => {
  let fixture: ComponentFixture<Escudo>;

  function pintar(tag: string, variante: 'normal' | 'oro' = 'normal'): SVGElement {
    fixture = TestBed.createComponent(Escudo);
    fixture.componentRef.setInput('tag', tag);
    fixture.componentRef.setInput('variante', variante);
    fixture.detectChanges();
    return (fixture.nativeElement as HTMLElement).querySelector('svg')!;
  }

  function pintarConLogo(url: string): HTMLElement {
    fixture = TestBed.createComponent(Escudo);
    fixture.componentRef.setInput('tag', 'VL');
    fixture.componentRef.setInput('logoUrl', url);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  it('dibuja el tag del equipo dentro del hexágono', () => {
    const svg = pintar('VL');
    expect(svg.querySelector('text')?.textContent?.trim()).toBe('VL');
    expect(svg.getAttribute('aria-label')).toBe('Escudo de VL');
  });

  it('usa letra más pequeña para tags largos, para que quepan', () => {
    expect(pintar('KC').querySelector('text')?.getAttribute('font-size')).toBe('19');
    expect(pintar('FLKES').querySelector('text')?.getAttribute('font-size')).toBe('15');
  });

  it('el líder lleva la variante dorada', () => {
    expect(pintar('VL', 'oro').querySelector('polygon')?.getAttribute('class')).toBe('oro');
  });

  it('si el equipo tiene logo, enseña la imagen en vez del hexágono', () => {
    const html = pintarConLogo('/api/equipos/7/logo?v=abc');

    expect(html.querySelector('img')?.getAttribute('alt')).toBe('Logo de VL');
    expect(html.querySelector('svg')).toBeNull();
  });

  it('si el logo no carga, vuelve al hexágono', () => {
    const html = pintarConLogo('/api/equipos/7/logo?v=roto');

    html.querySelector('img')!.dispatchEvent(new Event('error'));
    fixture.detectChanges();

    expect(html.querySelector('img')).toBeNull();
    expect(html.querySelector('svg')).not.toBeNull();
  });
});
