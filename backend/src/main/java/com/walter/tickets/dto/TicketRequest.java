package com.walter.tickets.dto;

import com.walter.tickets.model.Prioridad;
import jakarta.validation.constraints.*;

public record TicketRequest(
        @NotBlank @Size(max = 150) String titulo,
        @NotBlank @Size(max = 2000) String descripcion,
        @NotNull Prioridad prioridad
) {}