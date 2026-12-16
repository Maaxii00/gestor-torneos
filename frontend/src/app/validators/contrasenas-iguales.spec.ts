import { FormControl, FormGroup } from '@angular/forms';
import { contrasenasIguales } from './contrasenas-iguales';

describe('contrasenasIguales', () => {
  function grupo(password: string, confirmacion: string): FormGroup {
    return new FormGroup(
      { password: new FormControl(password), confirmacion: new FormControl(confirmacion) },
      { validators: contrasenasIguales },
    );
  }

  it('es válido cuando las dos contraseñas coinciden', () => {
    expect(grupo('secreta123', 'secreta123').hasError('contrasenasDistintas')).toBe(false);
  });

  it('marca el error cuando no coinciden', () => {
    expect(grupo('secreta123', 'secreta124').hasError('contrasenasDistintas')).toBe(true);
  });
});
