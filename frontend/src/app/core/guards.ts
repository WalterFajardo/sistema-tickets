import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { Rol } from './modelos';

// Solo deja pasar a quien tenga sesión y el rol indicado
export function rolGuard(rol: Rol): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);
    const sesion = auth.sesion();

    if (!sesion) {
      return router.parseUrl('/login');
    }
    return sesion.rol === rol || router.parseUrl(auth.rutaInicial());
  };
}

// Quien ya inició sesión no vuelve a ver login ni registro
export const invitadoGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return !auth.sesion() || inject(Router).parseUrl(auth.rutaInicial());
};

// La pantalla del código solo existe si hay uno pendiente
export const codigoGuard: CanActivateFn = () =>
  !!inject(AuthService).pendiente() || inject(Router).parseUrl('/login');
