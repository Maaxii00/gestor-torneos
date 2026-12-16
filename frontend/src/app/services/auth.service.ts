import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, map, of, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { LoginRequest, RegistroRequest, Usuario } from '../models/auth';

/**
 * El token vive en una cookie HttpOnly: este servicio NO puede verlo ni tocarlo.
 * Lo único que guarda es quién es el usuario, que le dice el back.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/auth`;

  readonly usuario = signal<Usuario | null>(null);
  readonly logueado = computed(() => this.usuario() !== null);
  readonly usuarioId = computed(() => this.usuario()?.id ?? null);

  /**
   * Se llama al arrancar la app: si el navegador tiene una cookie válida,
   * el back responde con el usuario. Si no, 401 y seguimos como invitado.
   * Nunca falla: así la app arranca aunque el back esté caído.
   */
  comprobarSesion(): Observable<void> {
    return this.http.get<Usuario>(`${this.url}/yo`).pipe(
      tap((usuario) => this.usuario.set(usuario)),
      map(() => undefined),
      catchError(() => {
        this.usuario.set(null);
        return of(undefined);
      }),
    );
  }

  login(datos: LoginRequest): Observable<Usuario> {
    return this.http.post<Usuario>(`${this.url}/login`, datos).pipe(
      tap((usuario) => this.usuario.set(usuario)),
    );
  }

  /** Pide al back que borre la cookie (JavaScript no puede) y olvida al usuario. */
  logout(): Observable<void> {
    return this.http.post<void>(`${this.url}/logout`, null).pipe(
      catchError(() => of(undefined)),
      tap(() => this.olvidarSesion()),
    );
  }

  /** Solo limpia el estado del front. Para cuando el back ya nos ha dicho que la sesión no vale. */
  olvidarSesion(): void {
    this.usuario.set(null);
  }

  registrar(datos: RegistroRequest): Observable<Usuario> {
    return this.http.post<Usuario>(`${environment.apiUrl}/usuarios`, datos);
  }
}
