package com.walter.tickets.service;

import com.walter.tickets.dto.LoginRequest;
import com.walter.tickets.dto.RegistroRequest;
import com.walter.tickets.dto.SesionResponse;
import com.walter.tickets.dto.VerificarCodigoRequest;
import com.walter.tickets.exception.ApiException;
import com.walter.tickets.model.TipoCodigo;
import com.walter.tickets.model.Usuario;
import com.walter.tickets.repository.UsuarioRepository;
import com.walter.tickets.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final CodigoService codigoService;
    private final JwtService jwtService;

    @Transactional
    public void registrar(RegistroRequest request) {
        String email = request.email().toLowerCase();

        // Si se registró antes pero nunca verificó, puede volver a intentarlo
        Usuario usuario = usuarioRepository.findByEmail(email).orElseGet(Usuario::new);
        if (usuario.isVerificado()) {
            throw new ApiException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        usuario.setNombre(request.nombre());
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuarioRepository.save(usuario);

        codigoService.generarYEnviar(usuario, TipoCodigo.REGISTRO);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public void verificarRegistro(VerificarCodigoRequest request) {
        Usuario usuario = validarCodigo(request, TipoCodigo.REGISTRO);
        usuario.setVerificado(true);
    }

    // Paso 1 del login: valida la contraseña y envía el código
    @Transactional
    public void login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email().toLowerCase())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));

        if (!usuario.isVerificado()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Primero verifica tu cuenta");
        }
        codigoService.generarYEnviar(usuario, TipoCodigo.LOGIN);
    }

    // Paso 2 del login: valida el código y entrega el JWT
    @Transactional(noRollbackFor = ApiException.class)
    public SesionResponse verificarLogin(VerificarCodigoRequest request) {
        Usuario usuario = validarCodigo(request, TipoCodigo.LOGIN);
        return new SesionResponse(jwtService.generar(usuario),
                usuario.getNombre(), usuario.getEmail(), usuario.getRol());
    }

    private Usuario validarCodigo(VerificarCodigoRequest request, TipoCodigo tipo) {
        Usuario usuario = usuarioRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Código incorrecto"));
        codigoService.validar(usuario, tipo, request.codigo());
        return usuario;
    }
}