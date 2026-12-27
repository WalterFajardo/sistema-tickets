package com.walter.tickets.controller;

import com.walter.tickets.dto.LoginRequest;
import com.walter.tickets.dto.MensajeResponse;
import com.walter.tickets.dto.RegistroRequest;
import com.walter.tickets.dto.SesionResponse;
import com.walter.tickets.dto.VerificarCodigoRequest;
import com.walter.tickets.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public MensajeResponse registrar(@Valid @RequestBody RegistroRequest request) {
        authService.registrar(request);
        return new MensajeResponse("Te enviamos un código a tu correo");
    }

    @PostMapping("/verificar")
    public MensajeResponse verificar(@Valid @RequestBody VerificarCodigoRequest request) {
        authService.verificarRegistro(request);
        return new MensajeResponse("Cuenta verificada, ya puedes iniciar sesión");
    }

    @PostMapping("/login")
    public MensajeResponse login(@Valid @RequestBody LoginRequest request) {
        authService.login(request);
        return new MensajeResponse("Te enviamos un código para iniciar sesión");
    }

    @PostMapping("/login/verificar")
    public SesionResponse verificarLogin(@Valid @RequestBody VerificarCodigoRequest request) {
        return authService.verificarLogin(request);
    }
}