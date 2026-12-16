import { urlOpgg } from './opgg';

describe('urlOpgg', () => {
  it('construye el enlace con región y Riot ID, codificando espacios y letras griegas', () => {
    expect(urlOpgg({ riotNombre: 'Jack Reacher', riotTag: 'MΛXΙ', region: 'EUW' }))
      .toBe('https://op.gg/es/lol/summoners/euw/Jack%20Reacher-M%CE%9BX%CE%99');
  });

  it('sin Riot ID no hay enlace', () => {
    expect(urlOpgg({ riotNombre: null, riotTag: null, region: 'EUW' })).toBeNull();
  });

  it('un nombre con caracteres especiales no puede cambiar la ruta del enlace', () => {
    expect(urlOpgg({ riotNombre: '../admin?x', riotTag: 'EUW', region: 'EUW' }))
      .toBe('https://op.gg/es/lol/summoners/euw/..%2Fadmin%3Fx-EUW');
  });
});
