package com.barberflow.notificationservice.dtos;

import com.barberflow.notificationservice.enums.CanalNotification;
import com.barberflow.notificationservice.enums.StatutEnvoi;
import com.barberflow.notificationservice.enums.TypeNotification;

import java.time.LocalDateTime;

/** Notification renvoyée par l'API (l'adresse email n'est pas exposée). */
public record NotificationDTO(
        Long id,
        TypeNotification type,
        Integer numeroTicket,
        String titre,
        String message,
        CanalNotification canal,
        StatutEnvoi statutEnvoi,
        Boolean lue,
        LocalDateTime dateCreation
) {}
