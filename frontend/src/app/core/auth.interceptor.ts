import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  const auth = inject(AuthService);
  const token = auth.sesion()?.token;

  // Sin sesión (login, registro) la petición sale tal cual
  if (!token) {
    return siguiente(peticion);
  }

  const conToken = peticion.clone({ setHeaders: { Authorization: `Bearer ${token}` } });

  return siguiente(conToken).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401) {
        auth.cerrarSesion('Tu sesión venció, vuelve a ingresar');
      }
      return throwError(() => error);
    })
  );
};
