package com.walter.tickets.controller;

import com.walter.tickets.dto.CambiarEstadoRequest;
import com.walter.tickets.dto.TicketResponse;
import com.walter.tickets.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/tickets")
@RequiredArgsConstructor
public class AdminController {

    private final TicketService ticketService;

    @GetMapping
    public List<TicketResponse> listarTodos() {
        return ticketService.listarTodos();
    }

    @PatchMapping("/{id}")
    public TicketResponse cambiarEstado(Authentication auth, @PathVariable Long id,
                                        @Valid @RequestBody CambiarEstadoRequest request) {
        return ticketService.cambiarEstado(id, request.estado(), auth.getName());
    }
}