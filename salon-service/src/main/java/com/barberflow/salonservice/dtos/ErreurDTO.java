package com.barberflow.salonservice.dtos;

import java.time.LocalDateTime;
import java.util.Map;

/** Format unique des erreurs renvoyées par l'API (lisible par un front ou par Postman). */
public record ErreurDTO(
        LocalDateTime date,
        int status,
        String erreur,
        String message,
        Map<String, String> details
) {}
