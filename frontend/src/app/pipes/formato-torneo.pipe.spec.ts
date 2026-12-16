import { FormatoTorneoPipe } from './formato-torneo.pipe';
import { EstadoTorneoPipe } from './estado-torneo.pipe';

describe('Pipes de torneo', () => {
  it('traduce cada formato a un texto legible', () => {
    const pipe = new FormatoTorneoPipe();
    expect(pipe.transform('LIGA_RAPIDA')).toBe('Liga rápida · Bo1');
    expect(pipe.transform('LIGA_CLASICA')).toBe('Liga clásica · Bo3');
    expect(pipe.transform('SUIZO')).toBe('Suizo');
  });

  it('traduce cada estado a un texto legible', () => {
    const pipe = new EstadoTorneoPipe();
    expect(pipe.transform('ABIERTO')).toBe('Abierto');
    expect(pipe.transform('EN_CURSO')).toBe('En curso');
    expect(pipe.transform('FINALIZADO')).toBe('Finalizado');
  });
});
