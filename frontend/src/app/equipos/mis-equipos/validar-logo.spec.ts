import { problemaConLogo, TAMANO_MAXIMO_LOGO } from './validar-logo';

describe('problemaConLogo', () => {
  function archivo(tipo: string, bytes: number): File {
    return new File([new Uint8Array(bytes)], 'logo', { type: tipo });
  }

  it('acepta PNG y JPG que no pasen de 1 MB', () => {
    expect(problemaConLogo(archivo('image/png', 1000))).toBeNull();
    expect(problemaConLogo(archivo('image/jpeg', TAMANO_MAXIMO_LOGO))).toBeNull();
  });

  it('rechaza SVG: puede llevar código JavaScript dentro', () => {
    expect(problemaConLogo(archivo('image/svg+xml', 100))).toContain('PNG o JPG');
  });

  it('rechaza archivos de más de 1 MB', () => {
    expect(problemaConLogo(archivo('image/png', TAMANO_MAXIMO_LOGO + 1))).toContain('1 MB');
  });
});
