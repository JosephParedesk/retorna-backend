package co.retorna.cambios.web;

import co.retorna.cambios.application.RecursoNoEncontrado;
import java.time.Instant;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Traduce los errores del dominio a codigos HTTP, sin filtrar detalles internos. */
@RestControllerAdvice
public class ManejadorDeErrores {

    @ExceptionHandler(RecursoNoEncontrado.class)
    public ProblemDetail noEncontrado(RecursoNoEncontrado error) {
        return problema(HttpStatus.NOT_FOUND, error.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail peticionInvalida(IllegalArgumentException error) {
        return problema(HttpStatus.BAD_REQUEST, error.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail estadoInvalido(IllegalStateException error) {
        return problema(HttpStatus.CONFLICT, error.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validacion(MethodArgumentNotValidException error) {
        String detalle = error.getBindingResult().getFieldErrors().stream()
                .map(campo -> campo.getField() + ": " + campo.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return problema(HttpStatus.BAD_REQUEST, detalle);
    }

    private static ProblemDetail problema(HttpStatus estado, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado,
                detalle == null ? estado.getReasonPhrase() : detalle);
        problema.setProperty("momento", Instant.now());
        return problema;
    }
}
