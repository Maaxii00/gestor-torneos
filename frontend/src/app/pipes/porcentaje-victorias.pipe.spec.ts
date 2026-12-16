import { PorcentajeVictoriasPipe } from './porcentaje-victorias.pipe';

describe('PorcentajeVictoriasPipe', () => {
  const pipe = new PorcentajeVictoriasPipe();

  it('redondea al entero más cercano', () => {
    expect(pipe.transform({ seriesGanadas: 7, seriesJugadas: 9 })).toBe('78 %');
  });

  it('sin series jugadas da 0 % en vez de dividir entre cero', () => {
    expect(pipe.transform({ seriesGanadas: 0, seriesJugadas: 0 })).toBe('0 %');
  });
});
