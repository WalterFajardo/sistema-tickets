import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { mensajeDeError } from '../../core/api';
import { AuthService, CodigoPendiente } from '../../core/auth.service';

@Component({
  selector: 'app-codigo',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './codigo.html'
})
export class Codigo {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  // codigoGuard garantiza que hay un código pendiente
  protected readonly pendiente = this.auth.pendiente() as CodigoPendiente;
  protected readonly enviando = signal(false);
  protected readonly error = signal('');

  protected readonly codigo = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.pattern(/^\d{6}$/)]
  });

  protected enviar(): void {
    if (this.codigo.invalid) {
      this.codigo.markAsTouched();
      return;
    }
    this.enviando.set(true);
    this.error.set('');

    if (this.pendiente.tipo === 'registro') {
      this.auth.verificarRegistro(this.pendiente.email, this.codigo.value).subscribe({
        next: respuesta => {
          this.auth.aviso.set(respuesta.mensaje);
          this.router.navigateByUrl('/login');
        },
        error: (e: HttpErrorResponse) => this.fallar(e)
      });
    } else {
      this.auth.verificarLogin(this.pendiente.email, this.codigo.value).subscribe({
        next: () => this.router.navigateByUrl(this.auth.rutaInicial()),
        error: (e: HttpErrorResponse) => this.fallar(e)
      });
    }
  }

  private fallar(e: HttpErrorResponse): void {
    this.error.set(mensajeDeError(e));
    this.enviando.set(false);
  }
}
