import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { environment } from '../../environments/environment';

/**
 * Ya no añade el token: la cookie la manda el navegador solo.
 * Su único trabajo es reaccionar si el back dice que la sesión ha caducado.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const esNuestraApi = req.url.startsWith(environment.apiUrl);
  const esComprobacion = req.url === `${environment.apiUrl}/auth/yo`;

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      // Si /auth/yo da 401 es normal (invitado): no hay que mandar a nadie al login.
      if (error.status === 401 && esNuestraApi && !esComprobacion && auth.logueado()) {
        auth.olvidarSesion();
        router.navigate(['/login']);
      }
      return throwError(() => error);
    }),
  );
};
