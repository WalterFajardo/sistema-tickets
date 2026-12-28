package com.walter.tickets.dto;

import com.walter.tickets.model.EstadoTicket;
import com.walter.tickets.model.Prioridad;
import com.walter.tickets.model.Ticket;
import java.time.LocalDateTime;

public record TicketResponse(
        Long id,
        String titulo,
        String descripcion,
        Prioridad prioridad,
        EstadoTicket estado,
        String creador,
        String asignado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
    public static TicketResponse de(Ticket t) {
        return new TicketResponse(
                t.getId(), t.getTitulo(), t.getDescripcion(),
                t.getPrioridad(), t.getEstado(),
                t.getCreador().getNombre(),
                t.getAsignado() == null ? null : t.getAsignado().getNombre(),
                t.getFechaCreacion(), t.getFechaActualizacion());
    }
}