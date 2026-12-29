import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api';
import { EstadoTicket, NuevoTicket, Ticket } from './modelos';

@Injectable({ providedIn: 'root' })
export class TicketService {
  private readonly http = inject(HttpClient);

  listarMios(): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(`${API_URL}/tickets`);
  }

  crear(ticket: NuevoTicket): Observable<Ticket> {
    return this.http.post<Ticket>(`${API_URL}/tickets`, ticket);
  }

  listarTodos(): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(`${API_URL}/admin/tickets`);
  }

  cambiarEstado(id: number, estado: EstadoTicket): Observable<Ticket> {
    return this.http.patch<Ticket>(`${API_URL}/admin/tickets/${id}`, { estado });
  }
}
