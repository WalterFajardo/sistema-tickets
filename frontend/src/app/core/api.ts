import { HttpErrorResponse } from '@angular/common/http';

export const API_URL = 'http://localhost:8080/api';

// Convierte un error HTTP en un mensaje que el usuario entiende
export function mensajeDeError(error: HttpErrorResponse): string {
  if (error.status === 0) {
    return 'No se pudo conectar con el servidor';
  }
  return error.error?.mensaje ?? 'Ocurrió un error, inténtalo de nuevo';
}
