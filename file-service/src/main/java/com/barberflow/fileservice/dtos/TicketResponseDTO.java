package com.barberflow.fileservice.dtos;

import com.barberflow.fileservice.enums.StatutTicket;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Ticket renvoyé au client. position et attenteEstimeeMinutes N'EXISTENT PAS dans l'entité :
 * elles sont calculées à chaque lecture. C'est ce qui justifie ici le pattern DTO.
 */
public record TicketResponseDTO(
        Long id,
        Integer numero,
        String codeSuivi,
        Long salonId,
        Long barbierId,
        Boolean premierDisponible,
        Long prestationId,
        String prestationNom,
        BigDecimal prix,
        Integer dureeEstimeeMinutes,
        String clientPrenom,
        StatutTicket statut,
        Integer position,
        Integer attenteEstimeeMinutes,
        LocalDateTime dateCreation,
        LocalDateTime dateAppel,
        LocalDateTime dateDebut,
        LocalDateTime dateFin
) {}
