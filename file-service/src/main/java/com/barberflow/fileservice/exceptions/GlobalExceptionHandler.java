package com.barberflow.fileservice.exceptions;

import com.barberflow.fileservice.dtos.ErreurDTO;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Traduit les exceptions en réponses HTTP au format ErreurDTO. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurDTO> introuvable(RessourceIntrouvableException ex) {
        return construire(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErreurDTO> regleMetier(RegleMetierException ex) {
        return construire(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    @ExceptionHandler(ServiceIndisponibleException.class)
    public ResponseEntity<ErreurDTO> indisponible(ServiceIndisponibleException ex) {
        return construire(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), null);
    }

    // Deux barbiers ont tenté de prendre le même client au même instant (@Version)
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErreurDTO> conflitConcurrent(OptimisticLockingFailureException ex) {
        return construire(HttpStatus.CONFLICT,
                "Ce client vient d'être pris en charge par un autre barbier, réessayez", null);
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
