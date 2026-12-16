import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TorneoDetalle } from './torneo-detalle';
import { Torneo } from '../../models/torneo';
import { environment } from '../../../environments/environment';

/** Un JWT de mentira: el front solo lee el campo sub, no comprueba la firma. */
function tokenDelUsuario(id: number): string {
  return `cabecera.${btoa(JSON.stringify({ sub: String(id) }))}.firma`;
}

describe('TorneoDetalle', () => {
  let fixture: ComponentFixture<TorneoDetalle>;
  let http: HttpTestingController;
  const api = environment.apiUrl;

  const torneo: Torneo = {
    id: 1, nombre: 'LEC', estado: 'ABIERTO', formato: 'LIGA_CLASICA',
    organizador: { id: 1, nombre: 'Maxi' }, creadoEn: '2026-10-28T13:22:26Z',
  };

  async function abrirComo(usuarioId: number | null): Promise<HTMLElement> {
    localStorage.clear();
    if (usuarioId !== null) {
      localStorage.setItem('token', tokenDelUsuario(usuarioId));
    }

    fixture = TestBed.createComponent(TorneoDetalle);
    http = TestBed.inject(HttpTestingController);
    fixture.componentRef.setInput('id', '1');
    fixture.detectChanges();

    http.expectOne(`${api}/torneos/1`).flush(torneo);
    http.expectOne(`${api}/torneos/1/clasificacion`).flush([]);
    http.expectOne(`${api}/torneos/1/calendario`).flush([]);
    http.expectOne(`${api}/torneos/1/inscripciones`).flush([]);
    if (usuarioId !== null) {
      http.expectOne(`${api}/equipos/mios`).flush([]);
    }
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TorneoDetalle],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
  });

  afterEach(() => http.verify());

  it('muestra el nombre del torneo', async () => {
    const html = await abrirComo(null);
    expect(html.querySelector('h2')?.textContent).toContain('LEC');
  });

  it('el organizador ve su panel', async () => {
    const html = await abrirComo(1);
    expect(html.textContent).toContain('Panel del organizador');
  });

  it('otro usuario no ve el panel del organizador', async () => {
    const html = await abrirComo(2);
    expect(html.textContent).not.toContain('Panel del organizador');
  });

  it('sin sesión tampoco ve el panel ni pide sus equipos', async () => {
    const html = await abrirComo(null);
    expect(html.textContent).not.toContain('Panel del organizador');
  });
});
