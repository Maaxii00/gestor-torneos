import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { Usuario } from '../models/auth';
import { environment } from '../../environments/environment';

describe('AuthService', () => {
  let auth: AuthService;
  let backend: HttpTestingController;
  const url = `${environment.apiUrl}/auth`;
  const maxi: Usuario = { id: 1, nombre: 'Maxi', email: 'maxi@test.com', rol: 'USUARIO' };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    auth = TestBed.inject(AuthService);
    backend = TestBed.inject(HttpTestingController);
  });

  afterEach(() => backend.verify());

  it('al arrancar, si el back reconoce la cookie, queda logueado', () => {
    auth.comprobarSesion().subscribe();
    backend.expectOne(`${url}/yo`).flush(maxi);

    expect(auth.logueado()).toBe(true);
    expect(auth.usuarioId()).toBe(1);
  });

  it('al arrancar, si el back responde 401, sigue como invitado sin romper nada', () => {
    let termino = false;
    auth.comprobarSesion().subscribe({ complete: () => (termino = true) });
    backend.expectOne(`${url}/yo`).flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(auth.logueado()).toBe(false);
    expect(termino).toBe(true);
  });

  it('el login guarda el usuario y nunca toca localStorage', () => {
    auth.login({ email: 'maxi@test.com', password: 'secreta' }).subscribe();
    backend.expectOne(`${url}/login`).flush(maxi);

    expect(auth.usuario()).toEqual(maxi);
    expect(localStorage.length).toBe(0);
  });

  it('el logout pide al back que borre la cookie y olvida al usuario', () => {
    auth.usuario.set(maxi);
    auth.logout().subscribe();

    const peticion = backend.expectOne(`${url}/logout`);
    expect(peticion.request.method).toBe('POST');
    peticion.flush(null, { status: 204, statusText: 'No Content' });

    expect(auth.logueado()).toBe(false);
  });

  it('si el logout falla en el back, el front olvida la sesión igualmente', () => {
    auth.usuario.set(maxi);
    auth.logout().subscribe();
    backend.expectOne(`${url}/logout`).flush(null, { status: 500, statusText: 'Error' });

    expect(auth.logueado()).toBe(false);
  });
});
