package com.franquicias.api.exception;

import com.franquicias.api.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebInputException;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Errores de validacion: @NotBlank, @Min, @NotNull
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(WebExchangeBindException ex) {
        String mensaje = ex.getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return construirRespuesta(HttpStatus.BAD_REQUEST, mensaje);
    }

    // Cuerpo vacio o JSON mal formado
    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<ErrorResponse> manejarCuerpoInvalido(ServerWebInputException ex) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, "El cuerpo de la peticion es invalido o esta vacio");
    }

    // Errores lanzados desde el Service (por ejemplo, 404 no encontrado)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> manejarResponseStatus(ResponseStatusException ex) {
        return construirRespuesta(HttpStatus.valueOf(ex.getStatusCode().value()), ex.getReason());
    }

    private ResponseEntity<ErrorResponse> construirRespuesta(HttpStatus status, String mensaje) {
        return ResponseEntity.status(status).body(new ErrorResponse(status.value(), mensaje));
    }
}
