import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Calendario } from './calendario';
import { Ronda } from '../../models/calendario';

describe('Calendario', () => {
  let fixture: ComponentFixture<Calendario>;

  const kc = { id: 2, nombre: 'Karmine Corp', tag: 'KC', logoUrl: null, logoTono: null };
  const g2 = { id: 37, nombre: 'G2 Esports', tag: 'G2', logoUrl: null, logoTono: null };

  const rondas: Ronda[] = [{
    id: 1, numero: 1, nombre: 'Jornada 1', victoriasParaGanarSerie: 2,
    fase: 'Liguilla', tipoFase: 'LIGA',
    series: [
      { id: 10, equipoA: kc, equipoB: g2, victoriasEquipoA: 2, victoriasEquipoB: 1,
        estado: 'FINALIZADA', ganador: kc },
      { id: 11, equipoA: g2, equipoB: kc, victoriasEquipoA: 0, victoriasEquipoB: 0,
        estado: 'PENDIENTE', ganador: null },
    ],
  }];

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [Calendario], providers: [provideRouter([])] }).compileComponents();
    fixture = TestBed.createComponent(Calendario);
    fixture.componentRef.setInput('rondas', rondas);
  });

  function series(): NodeListOf<HTMLElement> {
    fixture.detectChanges();
    return (fixture.nativeElement as HTMLElement).querySelectorAll('.series li');
  }

  it('muestra el marcador de las series jugadas y "vs" en las pendientes', () => {
    const [jugada, pendiente] = Array.from(series());
    expect(jugada.querySelector('.marcador')?.textContent).toContain('2 - 1');
    expect(pendiente.querySelector('.marcador')?.textContent).toContain('vs');
  });

  it('calcula el formato de la ronda: 2 victorias es un Bo3', () => {
    series();
    expect((fixture.nativeElement as HTMLElement).querySelector('.bo')?.textContent).toContain('Bo3');
  });

  it('sin ser organizador no hay botones', () => {
    expect((fixture.nativeElement as HTMLElement).querySelectorAll('button').length).toBe(0);
    series();
    expect((fixture.nativeElement as HTMLElement).querySelectorAll('button').length).toBe(0);
  });

  it('el organizador ve botones solo en las series sin terminar y avisa al pulsarlos', () => {
    fixture.componentRef.setInput('esOrganizador', true);
    const avisos: { serieId: number; ganadorId: number }[] = [];
    fixture.componentInstance.victoriaRegistrada.subscribe((e) => avisos.push(e));

    const [jugada, pendiente] = Array.from(series());
    expect(jugada.querySelectorAll('button').length).toBe(0);

    const botones = pendiente.querySelectorAll('button');
    expect(botones.length).toBe(2);

    (botones[1] as HTMLButtonElement).click();
    expect(avisos).toEqual([{ serieId: 11, ganadorId: kc.id }]);
  });
});
