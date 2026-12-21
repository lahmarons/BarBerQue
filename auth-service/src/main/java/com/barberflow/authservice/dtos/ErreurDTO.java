package com.barberflow.authservice.dtos;

import java.time.LocalDateTime;
import java.util.Map;

/** Format des erreurs de l'API. */
public record ErreurDTO(LocalDateTime date, int status, String erreur, String message, Map<String, String> details) {}
