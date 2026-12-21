package com.barberflow.notificationservice.dtos;

import java.time.LocalDateTime;

/**
 * Message reçu depuis RabbitMQ (JSON publié par file-service).
 * Copie locale : les deux services ne partagent aucune classe, seulement le format JSON.
 */
public record TicketEvenementDTO(
        String type,
        Long ticketId,
        Integer numero,
        String codeSuivi,
        Long salonId,
        Long barbierId,
        String barbierPrenom,
        Integer numeroFauteuil,
        String clientPrenom,
        String clientEmail,
        String clientTelephone,
        String prestationNom,
        Integer position,
        Integer attenteEstimeeMinutes,
        LocalDateTime date
) {}
