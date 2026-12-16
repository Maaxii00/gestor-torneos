import { Pipe, PipeTransform } from '@angular/core';

/** Series ganadas / series jugadas, redondeado. Sin series jugadas → 0 %. */
@Pipe({ name: 'porcentajeVictorias' })
export class PorcentajeVictoriasPipe implements PipeTransform {
  transform(fila: { seriesGanadas: number; seriesJugadas: number }): string {
    if (fila.seriesJugadas === 0) {
      return '0 %';
    }
    return `${Math.round((fila.seriesGanadas / fila.seriesJugadas) * 100)} %`;
  }
}
