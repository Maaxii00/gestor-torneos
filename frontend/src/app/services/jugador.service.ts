import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Jugador, JugadorRequest } from '../models/jugador';

@Injectable({ providedIn: 'root' })
export class JugadorService {

  private readonly http = inject(HttpClient);

  private url(equipoId: number): string {
    return `${environment.apiUrl}/equipos/${equipoId}/jugadores`;
  }

  deEquipo(equipoId: number): Observable<Jugador[]> {
    return this.http.get<Jugador[]>(this.url(equipoId));
  }

  agregar(equipoId: number, datos: JugadorRequest): Observable<Jugador> {
    return this.http.post<Jugador>(this.url(equipoId), datos);
  }

  editar(equipoId: number, jugadorId: number, datos: JugadorRequest): Observable<Jugador> {
    return this.http.put<Jugador>(`${this.url(equipoId)}/${jugadorId}`, datos);
  }

  quitar(equipoId: number, jugadorId: number): Observable<void> {
    return this.http.delete<void>(`${this.url(equipoId)}/${jugadorId}`);
  }
}
