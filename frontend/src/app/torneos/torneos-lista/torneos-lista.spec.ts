import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TorneosLista } from './torneos-lista';
import { Torneo } from '../../models/torneo';
import { environment } from '../../../environments/environment';

describe('TorneosLista', () => {
  let fixture: ComponentFixture<TorneosLista>;
  let http: HttpTestingController;

  const torneos: Torneo[] = [
    { id: 1, nombre: 'LEC', estado: 'FINALIZADO', formato: 'LIGA_CLASICA',
      organizador: { id: 1, nombre: 'Maxi' }, creadoEn: '2026-10-28T13:22:26Z' },
    { id: 2, nombre: 'Worlds', estado: 'ABIERTO', formato: 'SUIZO',
      organizador: { id: 1, nombre: 'Maxi' }, creadoEn: '2026-10-28T13:23:29Z' },
  ];

  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [TorneosLista],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(TorneosLista);
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  it('pinta los torneos que devuelve la API, con formato y estado legibles', async () => {
    http.expectOne(`${environment.apiUrl}/torneos`).flush(torneos);
    await fixture.whenStable();

    const filas = (fixture.nativeElement as HTMLElement).querySelectorAll('.lista li');
    expect(filas.length).toBe(2);
    expect(filas[0].textContent).toContain('LEC');
    expect(filas[0].textContent).toContain('Liga clásica');
    expect(filas[0].textContent).toContain('Finalizado');
  });

  it('muestra un aviso si la lista está vacía', async () => {
    http.expectOne(`${environment.apiUrl}/torneos`).flush([]);
    await fixture.whenStable();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('No hay torneos todavía');
  });

  it('muestra un error si la API falla', async () => {
    http.expectOne(`${environment.apiUrl}/torneos`)
      .flush(null, { status: 500, statusText: 'Server Error' });
    await fixture.whenStable();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('No se pudieron cargar los torneos');
  });
});
