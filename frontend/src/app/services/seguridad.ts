import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { Rol } from '../models/modelos';
import { Sesion } from './sesion';

export const credencialInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  const sesion = inject(Sesion);
  const router = inject(Router);
  const credencial = sesion.credencial();
  const esLogin = peticion.url.endsWith('/auth/login');

  const salida = credencial && !esLogin
    ? peticion.clone({ setHeaders: { Authorization: `Basic ${credencial}` } })
    : peticion;

  return siguiente(salida).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && !esLogin) {
        sesion.logout();
        router.navigate(['/login']);
      }
      return throwError(() => error);
    }),
  );
};

export const conSesion: CanActivateFn = () => {
  const sesion = inject(Sesion);
  return sesion.usuario() ? true : inject(Router).createUrlTree(['/login']);
};

export function conRol(...roles: Rol[]): CanActivateFn {
  return () => {
    const sesion = inject(Sesion);
    if (!sesion.usuario()) {
      return inject(Router).createUrlTree(['/login']);
    }
    return sesion.tieneRol(...roles) ? true : inject(Router).createUrlTree(['/panel']);
  };
}

export function mensajeDeError(error: HttpErrorResponse, porDefecto: string): string {
  if (error.status === 0) {
    return 'No hay conexión con el servidor';
  }
  return error.error?.detail ?? porDefecto;
}
