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
  let auth: AuthService;
  let navegaciones: unknown[];

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);

    navegaciones = [];
    const router = TestBed.inject(Router);
    router.navigate = ((comandos: unknown[]) => {
      navegaciones.push(comandos);
      return Promise.resolve(true);
    }) as Router['navigate'];
  });

  afterEach(() => backend.verify());

  function iniciarSesion(): void {
    auth.usuario.set({ id: 1, nombre: 'Maxi', email: 'maxi@test.com', rol: 'USUARIO' });
  }

  function responder401(url: string): void {
    http.get(url).subscribe({ error: () => {} });
    backend.expectOne(url).flush(null, { status: 401, statusText: 'Unauthorized' });
  }

  it('no añade ninguna cabecera Authorization: el token va en la cookie', () => {
    iniciarSesion();
    http.get(`${environment.apiUrl}/torneos`).subscribe();

    const peticion = backend.expectOne(`${environment.apiUrl}/torneos`);
    expect(peticion.request.headers.has('Authorization')).toBe(false);
    peticion.flush([]);
  });

  it('con un 401 de nuestra API cierra la sesión y manda al login', () => {
    iniciarSesion();
    responder401(`${environment.apiUrl}/equipos/mios`);

    expect(auth.logueado()).toBe(false);
    expect(navegaciones).toEqual([['/login']]);
  });

  it('el 401 de /auth/yo al arrancar no manda al login: solo eres invitado', () => {
    iniciarSesion();
    responder401(`${environment.apiUrl}/auth/yo`);

    expect(navegaciones).toEqual([]);
  });

  it('un 401 de otro dominio no toca nuestra sesión', () => {
    iniciarSesion();
    responder401('https://otra-web.com/datos');

    expect(auth.logueado()).toBe(true);
    expect(navegaciones).toEqual([]);
  });
});
