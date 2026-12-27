package com.walter.tickets.dto;

import com.walter.tickets.model.Rol;

public record SesionResponse(String token, String nombre, String email, Rol rol) {}