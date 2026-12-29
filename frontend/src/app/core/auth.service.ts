import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { API_URL } from './api';
import { Mensaje, Sesion } from './modelos';

const CLAVE_SESION = 'sesion';

// Quién está esperando un código y para qué
export interface CodigoPendiente {
  email: string;
  tipo: 'registro' | 'login';
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  readonly sesion = signal<Sesion | null>(this.leerSesion());
  readonly pendiente = signal<CodigoPendiente | null>(null);
  readonly aviso = signal('');

  registrar(datos: { nombre: string; email: string; password: string }): Observable<Mensaje> {
    return this.http.post<Mensaje>(`${API_URL}/auth/registro`, datos).pipe(
      tap(() => this.pendiente.set({ email: datos.email, tipo: 'registro' }))
    );
  }

  verificarRegistro(email: string, codigo: string): Observable<Mensaje> {
    return this.http.post<Mensaje>(`${API_URL}/auth/verificar`, { email, codigo }).pipe(
      tap(() => this.pendiente.set(null))
    );
  }

  // Paso 1: correo y contraseña. El backend envía un código
  login(datos: { email: string; password: string }): Observable<Mensaje> {
    return this.http.post<Mensaje>(`${API_URL}/auth/login`, datos).pipe(
      tap(() => this.pendiente.set({ email: datos.email, tipo: 'login' }))
    );
  }

  // Paso 2: con el código correcto se recibe el JWT
  verificarLogin(email: string, codigo: string): Observable<Sesion> {
    return this.http.post<Sesion>(`${API_URL}/auth/login/verificar`, { email, codigo }).pipe(
      tap(sesion => {
        sessionStorage.setItem(CLAVE_SESION, JSON.stringify(sesion));
        this.sesion.set(sesion);
        this.pendiente.set(null);
      })
    );
  }

  cerrarSesion(aviso = ''): void {
    sessionStorage.removeItem(CLAVE_SESION);
    this.sesion.set(null);
    this.aviso.set(aviso);
    this.router.navigateByUrl('/login');
  }

  rutaInicial(): string {
    return this.sesion()?.rol === 'ADMIN' ? '/admin' : '/panel';
  }

  private leerSesion(): Sesion | null {
    const guardada = sessionStorage.getItem(CLAVE_SESION);
    return guardada ? JSON.parse(guardada) : null;
  }
}
