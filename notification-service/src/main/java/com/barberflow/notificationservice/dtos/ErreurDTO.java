package com.barberflow.notificationservice.dtos;

import java.time.LocalDateTime;

/** Format des erreurs de l'API. */
public record ErreurDTO(LocalDateTime date, int status, String erreur, String message) {}
