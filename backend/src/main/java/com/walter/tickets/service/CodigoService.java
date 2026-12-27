package com.walter.tickets.service;

import com.walter.tickets.exception.ApiException;
import com.walter.tickets.model.CodigoVerificacion;
import com.walter.tickets.model.TipoCodigo;
import com.walter.tickets.model.Usuario;
import com.walter.tickets.repository.CodigoVerificacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CodigoService {

    private static final int MINUTOS_VALIDEZ = 10;
    private static final int MAX_INTENTOS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CodigoVerificacionRepository codigoRepository;
    private final EmailService emailService;

    @Transactional
    public void generarYEnviar(Usuario usuario, TipoCodigo tipo) {
        // Anula el código anterior: solo el último sirve
        codigoRepository.findFirstByUsuarioAndTipoAndUsadoFalseOrderByIdDesc(usuario, tipo)
                .ifPresent(anterior -> anterior.setUsado(true));

        CodigoVerificacion nuevo = new CodigoVerificacion();
        nuevo.setCodigo(String.format("%06d", RANDOM.nextInt(1_000_000)));
        nuevo.setExpiracion(LocalDateTime.now().plusMinutes(MINUTOS_VALIDEZ));
        nuevo.setTipo(tipo);
        nuevo.setUsuario(usuario);
        codigoRepository.save(nuevo);

        emailService.enviarCodigo(usuario.getEmail(), nuevo.getCodigo());
    }

    @Transactional(noRollbackFor = ApiException.class)
    public void validar(Usuario usuario, TipoCodigo tipo, String codigo) {
        CodigoVerificacion guardado = codigoRepository
                .findFirstByUsuarioAndTipoAndUsadoFalseOrderByIdDesc(usuario, tipo)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Solicita un código nuevo"));

        if (guardado.getExpiracion().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El código venció, solicita uno nuevo");
        }
        if (guardado.getIntentos() >= MAX_INTENTOS) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Demasiados intentos, solicita un código nuevo");
        }
        if (!guardado.getCodigo().equals(codigo)) {
            guardado.setIntentos(guardado.getIntentos() + 1);
            throw new ApiException(HttpStatus.BAD_REQUEST, "Código incorrecto");
        }
        guardado.setUsado(true);
    }
}