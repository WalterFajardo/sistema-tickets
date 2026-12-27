package com.walter.tickets.service;

import com.walter.tickets.dto.RegistroRequest;
import com.walter.tickets.dto.VerificarCodigoRequest;
import com.walter.tickets.exception.ApiException;
import com.walter.tickets.model.TipoCodigo;
import com.walter.tickets.model.Usuario;
import com.walter.tickets.repository.UsuarioRepository;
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
        Usuario usuario = usuarioRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Código incorrecto"));

        codigoService.validar(usuario, TipoCodigo.REGISTRO, request.codigo());
        usuario.setVerificado(true);
    }
}