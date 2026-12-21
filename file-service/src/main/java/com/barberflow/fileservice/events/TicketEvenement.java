package com.barberflow.fileservice.events;

import java.time.LocalDateTime;

/**
 * Message publié sur RabbitMQ (sérialisé en JSON).
 * Il contient tout ce dont notification-service a besoin pour prévenir le client,
 * sans avoir à rappeler file-service : c'est ce qui rend les deux services indépendants.
 */
public record TicketEvenement(
        TypeEvenement type,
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
