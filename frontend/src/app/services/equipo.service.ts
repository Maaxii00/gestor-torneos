import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Equipo } from '../models/equipo';

@Injectable({ providedIn: 'root' })
export class EquipoService {

  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/equipos`;

  obtener(id: number): Observable<Equipo> {
    return this.http.get<Equipo>(`${this.url}/${id}`);
  }

  mios(): Observable<Equipo[]> {
    return this.http.get<Equipo[]>(`${this.url}/mios`);
  }

  crear(datos: { nombre: string; tag: string }): Observable<Equipo> {
    return this.http.post<Equipo>(this.url, datos);
  }

  /**
   * FormData = el formato multipart que usan los formularios con archivos.
   * No ponemos Content-Type a mano: el navegador lo añade solo con el "boundary"
   * (el separador entre campos) que el servidor necesita para leerlo.
   */
  subirLogo(equipoId: number, archivo: File): Observable<Equipo> {
    const datos = new FormData();
    datos.append('logo', archivo);
    return this.http.put<Equipo>(`${this.url}/${equipoId}/logo`, datos);
  }

  quitarLogo(equipoId: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${equipoId}/logo`);
  }
}
