package com.walter.tickets.controller;

import com.walter.tickets.dto.TicketRequest;
import com.walter.tickets.dto.TicketResponse;
import com.walter.tickets.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping
    public List<TicketResponse> listar(Authentication auth) {
        return ticketService.listarMios(auth.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse crear(Authentication auth, @Valid @RequestBody TicketRequest request) {
        return ticketService.crear(auth.getName(), request);
    }
}