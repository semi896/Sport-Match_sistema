package com.example.Sportmatch.Exceptions;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @Autowired
    private MessageSource messageSource;

    private ResponseEntity<Map<String, Object>> respuesta(String mensaje, HttpStatus estado) {
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("timestamp", LocalDateTime.now());
        cuerpo.put("mensaje", mensaje);
        cuerpo.put("estado", estado.value());
        return new ResponseEntity<>(cuerpo, estado);
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> handleNoEncontrado(RecursoNoEncontradoException ex) {
        return respuesta(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<Map<String, Object>> handleConflicto(ConflictoException ex) {
        return respuesta(ex.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(AccesoNoPermitidoException.class)
    public ResponseEntity<Map<String, Object>> handleAcceso(AccesoNoPermitidoException ex) {
        return respuesta(ex.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<Map<String, Object>> handleCredenciales(CredencialesInvalidasException ex) {
        return respuesta(ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, Object>> handleReglaNegocio(ReglaNegocioException ex) {
        return respuesta(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleJsonInvalido(HttpMessageNotReadableException ex) {
        String mensaje = messageSource.getMessage("error.datos_obligatorios", null, LocaleContextHolder.getLocale());
        return respuesta(mensaje, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleAllExceptions(Exception ex) {
        String mensaje = messageSource.getMessage("error.general", null, LocaleContextHolder.getLocale());
        return respuesta(mensaje, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
