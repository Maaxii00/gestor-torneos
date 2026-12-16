import { TestBed } from '@angular/core/testing';
import { TemaService } from './tema.service';

describe('TemaService', () => {
  function crear(): TemaService {
    const servicio = TestBed.inject(TemaService);
    TestBed.tick(); // ejecuta el effect que actualiza el <html>
    return servicio;
  }

  beforeEach(() => {
    localStorage.clear();
    delete document.documentElement.dataset['tema'];
  });

  it('sin preferencia guardada usa el oscuro y lo aplica al <html>', () => {
    const servicio = crear();

    expect(servicio.tema()).toBe('oscuro');
    expect(document.documentElement.dataset['tema']).toBe('oscuro');
  });

  it('respeta el tema que el usuario eligió en otra visita', () => {
    localStorage.setItem('tema', 'claro');

    expect(crear().tema()).toBe('claro');
  });

  it('alternar cambia el tema, lo aplica y lo recuerda', () => {
    const servicio = crear();

    servicio.alternar();
    TestBed.tick();

    expect(servicio.tema()).toBe('claro');
    expect(document.documentElement.dataset['tema']).toBe('claro');
    expect(localStorage.getItem('tema')).toBe('claro');
  });

  it('un valor raro guardado se ignora', () => {
    localStorage.setItem('tema', '<script>');

    expect(crear().tema()).toBe('oscuro');
  });
});
