import { Pipe, PipeTransform } from '@angular/core';
import { Posicion } from '../models/jugador';

const TEXTOS: Record<Posicion, string> = {
  TOP: 'Top',
  JUNGLA: 'Jungla',
  MID: 'Mid',
  ADC: 'ADC',
  SUPPORT: 'Support',
  SUPLENTE: 'Suplente',
};

@Pipe({ name: 'posicion' })
export class PosicionPipe implements PipeTransform {
  transform(posicion: Posicion): string {
    return TEXTOS[posicion];
  }
}
