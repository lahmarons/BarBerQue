package com.barberflow.salonservice.dtos;

import com.barberflow.salonservice.enums.StatutBarbier;
import jakarta.validation.constraints.NotNull;

/** Corps de la requête PUT qui change le statut d'un barbier (utilisée aussi par file-service). */
public record StatutBarbierRequestDTO(
        @NotNull(message = "Le statut est obligatoire") StatutBarbier statut
) {}
