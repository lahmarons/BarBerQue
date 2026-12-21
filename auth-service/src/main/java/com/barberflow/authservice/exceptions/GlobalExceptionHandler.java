package com.barberflow.authservice.exceptions;

import com.barberflow.authservice.dtos.ErreurDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IdentifiantsInvalidesException.class)
    public ResponseEntity<ErreurDTO> identifiants(IdentifiantsInvalidesException ex) {
        return construire(HttpStatus.UNAUTHORIZED, ex.getMessage(), null);
    }

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErreurDTO> regleMetier(RegleMetierException ex) {
        return construire(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurDTO> validation(MethodArgumentNotValidException ex) {
        Map<String, String> details = new LinkedHashMap<>();
        for (FieldError erreur : ex.getBindingResult().getFieldErrors()) {
            details.put(erreur.getField(), erreur.getDefaultMessage());
        }
        return construire(HttpStatus.BAD_REQUEST, "Données invalides", details);
    }

    private ResponseEntity<ErreurDTO> construire(HttpStatus status, String message, Map<String, String> details) {
        return ResponseEntity.status(status).body(new ErreurDTO(LocalDateTime.now(), status.value(),
                status.getReasonPhrase(), message, details));
    }
}
