import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { App } from './app';
import { AuthService } from './services/auth.service';

describe('App', () => {
  function crear(): HTMLElement {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
  });

  it('muestra el nombre de la aplicación', () => {
    const logo = crear().querySelector('.logo')?.textContent ?? '';
    expect(logo).toContain('Gestor');
    expect(logo).toContain('de torneos');
  });

  it('sin sesión ofrece entrar y registrarse', () => {
    const texto = crear().querySelector('nav')?.textContent ?? '';
    expect(texto).toContain('Entrar');
    expect(texto).toContain('Registrarse');
    expect(texto).not.toContain('Cerrar sesión');
  });

  it('con sesión ofrece mis equipos y cerrar sesión', () => {
    TestBed.inject(AuthService).usuario.set({ id: 1, nombre: 'Maxi', email: 'maxi@test.com', rol: 'USUARIO' });
    const texto = crear().querySelector('nav')?.textContent ?? '';
    expect(texto).toContain('Mis equipos');
    expect(texto).toContain('Cerrar sesión');
    expect(texto).not.toContain('Entrar');
  });
});
