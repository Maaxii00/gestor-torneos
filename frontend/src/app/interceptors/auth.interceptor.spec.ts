import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from '../services/auth.service';
import { environment } from '../../environments/environment';

describe('authInterceptor', () => {
  let http: HttpClient;
  let backend: HttpTestingController;

  function preparar(token: string | null): void {
    localStorage.clear();
    if (token) {
      localStorage.setItem('token', token);
    }
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
  }

  afterEach(() => backend.verify());

  it('añade el token a las peticiones de nuestra API', () => {
    preparar('mi-token');
    http.get(`${environment.apiUrl}/torneos`).subscribe();

    const peticion = backend.expectOne(`${environment.apiUrl}/torneos`);
    expect(peticion.request.headers.get('Authorization')).toBe('Bearer mi-token');
    peticion.flush([]);
  });

  it('no envía el token a otros dominios', () => {
    preparar('mi-token');
    http.get('https://otra-web.com/datos').subscribe();

    const peticion = backend.expectOne('https://otra-web.com/datos');
    expect(peticion.request.headers.has('Authorization')).toBe(false);
    peticion.flush({});
  });

  it('sin sesión no añade nada', () => {
    preparar(null);
    http.get(`${environment.apiUrl}/torneos`).subscribe();

    const peticion = backend.expectOne(`${environment.apiUrl}/torneos`);
    expect(peticion.request.headers.has('Authorization')).toBe(false);
    peticion.flush([]);
  });

  it('con un 401 cierra la sesión y manda al login', () => {
    preparar('token-caducado');
    const router = TestBed.inject(Router);
    const navegaciones: unknown[] = [];
    router.navigate = ((comandos: unknown[]) => {
      navegaciones.push(comandos);
      return Promise.resolve(true);
    }) as Router['navigate'];

    http.get(`${environment.apiUrl}/equipos/mios`).subscribe({ error: () => {} });
    backend.expectOne(`${environment.apiUrl}/equipos/mios`)
      .flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(TestBed.inject(AuthService).logueado()).toBe(false);
    expect(localStorage.getItem('token')).toBeNull();
    expect(navegaciones).toEqual([['/login']]);
  });
});
