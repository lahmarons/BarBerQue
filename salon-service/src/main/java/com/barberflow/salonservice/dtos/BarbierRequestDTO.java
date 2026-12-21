package com.barberflow.salonservice.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** Données reçues pour créer ou modifier un barbier. */
public record BarbierRequestDTO(
        @NotNull(message = "Le salon est obligatoire") Long salonId,
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String nom,
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 100) String prenom,
        @NotNull(message = "Le numéro de fauteuil est obligatoire")
        @Positive(message = "Le numéro de fauteuil doit être positif") Integer numeroFauteuil,
        @Size(max = 255) String photoUrl,
        Set<Long> prestationIds
) {}
