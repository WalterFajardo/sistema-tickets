package com.walter.tickets.dto;

import com.walter.tickets.model.EstadoTicket;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoRequest(@NotNull EstadoTicket estado) {}