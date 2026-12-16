/** Mismas reglas que el back, para avisar al momento sin esperar al servidor.
 *  (El back vuelve a comprobarlo todo: esto es solo comodidad para el usuario). */
export const TAMANO_MAXIMO_LOGO = 1024 * 1024;
const TIPOS_PERMITIDOS = ['image/png', 'image/jpeg'];

export function problemaConLogo(archivo: File): string | null {
  if (!TIPOS_PERMITIDOS.includes(archivo.type)) {
    return 'El logo tiene que ser una imagen PNG o JPG';
  }
  if (archivo.size > TAMANO_MAXIMO_LOGO) {
    return 'El logo no puede pesar más de 1 MB';
  }
  return null;
}
