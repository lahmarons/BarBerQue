package com.barberflow.fileservice.dtos;

import java.time.LocalDateTime;
import java.util.Map;

/** Format unique des erreurs de l'API. */
public record ErreurDTO(
        LocalDateTime date,
        int status,
        String erreur,
        String message,
        Map<String, String> details
) {}
