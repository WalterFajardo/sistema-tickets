import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { mensajeDeError } from '../../core/api';
import { NOMBRE_ESTADO, NOMBRE_PRIORIDAD, Prioridad, Ticket } from '../../core/modelos';
import { TicketService } from '../../core/ticket.service';

@Component({
  selector: 'app-panel',
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './panel.html'
})
export class Panel {
  private readonly ticketService = inject(TicketService);

  protected readonly tickets = signal<Ticket[]>([]);
  protected readonly cargando = signal(true);
  protected readonly enviando = signal(false);
  protected readonly error = signal('');

  protected readonly nombreEstado = NOMBRE_ESTADO;
  protected readonly nombrePrioridad = NOMBRE_PRIORIDAD;
  protected readonly prioridades: Prioridad[] = ['BAJA', 'MEDIA', 'ALTA'];

  protected readonly form = inject(NonNullableFormBuilder).group({
    titulo: ['', [Validators.required, Validators.maxLength(150)]],
    descripcion: ['', [Validators.required, Validators.maxLength(2000)]],
    prioridad: ['MEDIA' as Prioridad, Validators.required]
  });

  constructor() {
    this.ticketService.listarMios().subscribe({
      next: tickets => {
        this.tickets.set(tickets);
        this.cargando.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.error.set(mensajeDeError(e));
        this.cargando.set(false);
      }
    });
  }

  protected crear(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.error.set('');

    this.ticketService.crear(this.form.getRawValue()).subscribe({
      next: nuevo => {
        this.tickets.update(lista => [nuevo, ...lista]);
        this.form.reset();
        this.enviando.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.error.set(mensajeDeError(e));
        this.enviando.set(false);
      }
    });
  }
}
