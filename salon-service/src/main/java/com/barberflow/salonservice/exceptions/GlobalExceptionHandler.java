package com.barberflow.salonservice.exceptions;

import com.barberflow.salonservice.dtos.ErreurDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduit les exceptions en réponses HTTP propres, au même format pour toute l'API.
 * Sans cette classe, le client recevrait une erreur 500 générique.
 */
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

    // Erreurs de validation (@Valid) : on renvoie le message de chaque champ invalide
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurDTO> validation(MethodArgumentNotValidException ex) {
        Map<String, String> details = new LinkedHashMap<>();
        for (FieldError erreur : ex.getBindingResult().getFieldErrors()) {
            details.put(erreur.getField(), erreur.getDefaultMessage());
        }
        return construire(HttpStatus.BAD_REQUEST, "Données invalides", details);
    }

    private ResponseEntity<ErreurDTO> construire(HttpStatus status, String message, Map<String, String> details) {
        ErreurDTO erreur = new ErreurDTO(LocalDateTime.now(), status.value(),
                status.getReasonPhrase(), message, details);
        return ResponseEntity.status(status).body(erreur);
    }
}
