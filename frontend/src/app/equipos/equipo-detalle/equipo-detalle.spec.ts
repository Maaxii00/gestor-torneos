import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { EquipoDetalle } from './equipo-detalle';
import { AuthService } from '../../services/auth.service';
import { Equipo } from '../../models/equipo';
import { Jugador } from '../../models/jugador';
import { environment } from '../../../environments/environment';

describe('EquipoDetalle', () => {
  let fixture: ComponentFixture<EquipoDetalle>;
  let http: HttpTestingController;
  const url = `${environment.apiUrl}/equipos/7`;

  const equipo: Equipo = {
    id: 7, nombre: 'Void Lynx', tag: 'VL', logoUrl: null, logoTono: null, capitan: { id: 1, nombre: 'Maxi' },
  };
  const plantilla: Jugador[] = [
    { id: 1, nick: 'Maaxii10', posicion: 'ADC', riotNombre: 'Jack Reacher', riotTag: 'MΛXΙ', region: 'EUW', aceptaEstadisticas: true },
    { id: 2, nick: 'SinRiot', posicion: 'SUPPORT', riotNombre: null, riotTag: null, region: 'EUW', aceptaEstadisticas: false },
  ];

  async function abrirComo(usuarioId: number | null): Promise<HTMLElement> {
    await TestBed.configureTestingModule({
      imports: [EquipoDetalle],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    TestBed.inject(AuthService).usuario.set(
      usuarioId === null ? null : { id: usuarioId, nombre: 'Alguien', email: 'a@t.com', rol: 'USUARIO' },
    );
    fixture = TestBed.createComponent(EquipoDetalle);
    http = TestBed.inject(HttpTestingController);
    fixture.componentRef.setInput('id', '7');
    fixture.detectChanges();

    http.expectOne(url).flush(equipo);
    http.expectOne(`${url}/jugadores`).flush(plantilla);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  afterEach(() => http.verify());

  it('enseña la plantilla con un enlace a OP.GG solo para quien tiene Riot ID', async () => {
    const html = await abrirComo(null);

    const filas = html.querySelectorAll('.plantilla li');
    expect(filas.length).toBe(2);

    const enlace = filas[0].querySelector('a[target=_blank]') as HTMLAnchorElement;
    expect(enlace.href).toContain('op.gg/es/lol/summoners/euw/');
    expect(enlace.rel).toBe('noopener noreferrer');
    expect(filas[1].querySelector('a[target=_blank]')).toBeNull();
  });

  it('un visitante no ve los botones de gestión', async () => {
    const html = await abrirComo(null);

    expect(html.textContent).not.toContain('Añadir jugador');
    expect(html.textContent).not.toContain('Quitar');
  });

  it('el capitán añade un jugador y la casilla de consentimiento empieza desmarcada', async () => {
    const html = await abrirComo(1);

    (Array.from(html.querySelectorAll('button')).find((b) => b.textContent?.includes('Añadir jugador')))!.click();
    fixture.detectChanges();

    const casilla = html.querySelector('input[type=checkbox]') as HTMLInputElement;
    expect(casilla.checked).toBe(false);

    const nick = html.querySelector('input[formControlName=nick]') as HTMLInputElement;
    nick.value = 'Nuevo';
    nick.dispatchEvent(new Event('input'));
    (html.querySelector('form') as HTMLFormElement).dispatchEvent(new Event('submit'));

    const peticion = http.expectOne(`${url}/jugadores`);
    expect(peticion.request.method).toBe('POST');
    expect(peticion.request.body).toEqual(expect.objectContaining({
      nick: 'Nuevo', riotNombre: null, riotTag: null, aceptaEstadisticas: false,
    }));
    peticion.flush({ ...plantilla[1], id: 3, nick: 'Nuevo' });
    http.expectOne(`${url}/jugadores`).flush(plantilla);
  });

  it('no envía un Riot ID a medias', async () => {
    const html = await abrirComo(1);
    (Array.from(html.querySelectorAll('button')).find((b) => b.textContent?.includes('Añadir jugador')))!.click();
    fixture.detectChanges();

    for (const [campo, valor] of [['nick', 'Nuevo'], ['riotNombre', 'Jack Reacher']]) {
      const input = html.querySelector(`input[formControlName=${campo}]`) as HTMLInputElement;
      input.value = valor;
      input.dispatchEvent(new Event('input'));
    }
    (html.querySelector('form') as HTMLFormElement).dispatchEvent(new Event('submit'));
    fixture.detectChanges();

    http.expectNone(`${url}/jugadores`);
    expect(html.textContent).toContain('El Riot ID necesita nombre y tag');
  });
});
