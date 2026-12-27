package com.walter.tickets.dto;

import jakarta.validation.constraints.*;

public record VerificarCodigoRequest(
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "\\d{6}") String codigo
) {}