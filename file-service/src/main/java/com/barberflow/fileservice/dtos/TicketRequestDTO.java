package com.barberflow.fileservice.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Données saisies sur la borne pour prendre un ticket.
 * barbierId vide (null) = « premier barbier disponible ».
 */
public record TicketRequestDTO(
        @NotNull(message = "Le salon est obligatoire") Long salonId,
        Long barbierId,
        @NotNull(message = "La prestation est obligatoire") Long prestationId,
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 100) String clientPrenom,
        @Size(max = 20) String clientTelephone,
        @Email(message = "Adresse email invalide") @Size(max = 150) String clientEmail
) {}
