package com.walter.tickets.service;

import com.walter.tickets.dto.TicketRequest;
import com.walter.tickets.dto.TicketResponse;
import com.walter.tickets.exception.ApiException;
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
        Usuario creador = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        Ticket ticket = new Ticket();
        ticket.setTitulo(request.titulo());
        ticket.setDescripcion(request.descripcion());
        ticket.setPrioridad(request.prioridad());
        ticket.setCreador(creador);
        return TicketResponse.de(ticketRepository.save(ticket));
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> listarMios(String email) {
        return ticketRepository.findByCreadorEmailOrderByFechaCreacionDesc(email)
                .stream().map(TicketResponse::de).toList();
    }
}