import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { MisEquipos } from './mis-equipos';
import { Equipo } from '../../models/equipo';
import { environment } from '../../../environments/environment';

describe('MisEquipos', () => {
  let fixture: ComponentFixture<MisEquipos>;
  let http: HttpTestingController;
  const url = `${environment.apiUrl}/equipos`;

  const voidLynx: Equipo = {
    id: 7, nombre: 'Void Lynx', tag: 'VL', logoUrl: null, logoTono: null, capitan: { id: 1, nombre: 'Maxi' },
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MisEquipos],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(MisEquipos);
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    http.expectOne(`${url}/mios`).flush([voidLynx]);
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  function html(): HTMLElement {
    return fixture.nativeElement as HTMLElement;
  }

  /** Simula que el usuario elige un archivo en el selector. */
  function elegirArchivo(archivo: File): void {
    const selector = html().querySelector('input[type=file]') as HTMLInputElement;
    Object.defineProperty(selector, 'files', { value: [archivo], configurable: true });
    selector.dispatchEvent(new Event('change'));
  }

  it('sin logo enseña el escudo por defecto y el botón "Subir logo"', () => {
    expect(html().querySelector('app-escudo svg')).not.toBeNull();
    expect(html().textContent).toContain('Subir logo');
  });

  it('sube el logo como multipart y después lo muestra', async () => {
    elegirArchivo(new File([new Uint8Array(10)], 'logo.png', { type: 'image/png' }));

    const peticion = http.expectOne(`${url}/7/logo`);
    expect(peticion.request.method).toBe('PUT');
    expect((peticion.request.body as FormData).get('logo')).toBeInstanceOf(File);

    peticion.flush({ ...voidLynx, logoUrl: '/api/equipos/7/logo?v=abc' });
    await fixture.whenStable();

    expect(html().querySelector('app-escudo img')?.getAttribute('src')).toBe('/api/equipos/7/logo?v=abc');
    expect(html().textContent).toContain('Cambiar logo');
  });

  it('un SVG se rechaza en el navegador, sin llegar a enviarse', async () => {
    elegirArchivo(new File(['<svg></svg>'], 'logo.svg', { type: 'image/svg+xml' }));
    await fixture.whenStable();

    http.expectNone(`${url}/7/logo`);
    expect(html().textContent).toContain('PNG o JPG');
  });

  it('si el back rechaza la imagen, se ve su mensaje', async () => {
    elegirArchivo(new File([new Uint8Array(10)], 'logo.png', { type: 'image/png' }));

    http.expectOne(`${url}/7/logo`).flush(
      { mensaje: 'No se ha podido leer la imagen' },
      { status: 400, statusText: 'Bad Request' },
    );
    await fixture.whenStable();

    expect(html().textContent).toContain('No se ha podido leer la imagen');
  });
});
