package com.walter.tickets.service;

import com.walter.tickets.dto.TicketRequest;
import com.walter.tickets.dto.TicketResponse;
import com.walter.tickets.exception.ApiException;
import com.walter.tickets.model.EstadoTicket;
import com.walter.tickets.model.Ticket;
import com.walter.tickets.model.Usuario;
import com.walter.tickets.repository.TicketRepository;
import com.walter.tickets.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public TicketResponse crear(String email, TicketRequest request) {
        Ticket ticket = new Ticket();
        ticket.setTitulo(request.titulo());
        ticket.setDescripcion(request.descripcion());
        ticket.setPrioridad(request.prioridad());
        ticket.setCreador(buscarUsuario(email));
        return TicketResponse.de(ticketRepository.save(ticket));
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> listarMios(String email) {
        return ticketRepository.findByCreadorEmailOrderByFechaCreacionDesc(email)
                .stream().map(TicketResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> listarTodos() {
        return ticketRepository.findAllByOrderByFechaCreacionDesc()
                .stream().map(TicketResponse::de).toList();
    }

    // El admin que cambia el estado queda como responsable del ticket
    @Transactional
    public TicketResponse cambiarEstado(Long id, EstadoTicket estado, String emailAdmin) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "El ticket no existe"));
        ticket.setEstado(estado);
        ticket.setAsignado(buscarUsuario(emailAdmin));
        return TicketResponse.de(ticketRepository.saveAndFlush(ticket));
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
    }
}