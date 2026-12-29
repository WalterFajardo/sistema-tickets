import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { mensajeDeError } from '../../core/api';
import { EstadoTicket, NOMBRE_ESTADO, NOMBRE_PRIORIDAD, Ticket } from '../../core/modelos';
import { TicketService } from '../../core/ticket.service';

@Component({
  selector: 'app-admin',
  imports: [DatePipe],
  templateUrl: './admin.html'
})
export class Admin {
  private readonly ticketService = inject(TicketService);

  protected readonly tickets = signal<Ticket[]>([]);
  protected readonly filtro = signal<EstadoTicket | null>(null);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');

  protected readonly nombreEstado = NOMBRE_ESTADO;
  protected readonly nombrePrioridad = NOMBRE_PRIORIDAD;
  protected readonly estados: EstadoTicket[] = ['ABIERTO', 'EN_PROCESO', 'CERRADO'];

  // Se recalculan solos cuando cambian los tickets o el filtro
  protected readonly visibles = computed(() => {
    const filtro = this.filtro();
    return filtro ? this.tickets().filter(t => t.estado === filtro) : this.tickets();
  });
  protected readonly conteo = computed(() => {
    const total: Record<EstadoTicket, number> = { ABIERTO: 0, EN_PROCESO: 0, CERRADO: 0 };
    this.tickets().forEach(t => total[t.estado]++);
    return total;
  });

  constructor() {
    this.cargar();
  }

  protected cambiarEstado(ticket: Ticket, evento: Event): void {
    const estado = (evento.target as HTMLSelectElement).value as EstadoTicket;
    this.error.set('');

    this.ticketService.cambiarEstado(ticket.id, estado).subscribe({
      next: actualizado => this.tickets.update(lista =>
        lista.map(t => (t.id === actualizado.id ? actualizado : t))),
      error: (e: HttpErrorResponse) => {
        this.error.set(mensajeDeError(e));
        this.cargar(); // vuelve a mostrar el estado real
      }
    });
  }

  private cargar(): void {
    this.ticketService.listarTodos().subscribe({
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
}
