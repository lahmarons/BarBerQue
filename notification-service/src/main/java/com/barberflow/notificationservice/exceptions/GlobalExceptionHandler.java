package com.barberflow.notificationservice.exceptions;

import com.barberflow.notificationservice.dtos.ErreurDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurDTO> introuvable(RessourceIntrouvableException ex) {
        HttpStatus s = HttpStatus.NOT_FOUND;
        return ResponseEntity.status(s).body(new ErreurDTO(LocalDateTime.now(), s.value(), s.getReasonPhrase(), ex.getMessage()));
    }
}
