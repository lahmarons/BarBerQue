package com.barberflow.salonservice.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Données reçues pour créer ou modifier un salon.
 * Les annotations de validation sont vérifiées par @Valid dans le contrôleur.
 */
public record SalonRequestDTO(
        @NotBlank(message = "Le nom du salon est obligatoire")
        @Size(max = 100) String nom,
        @Size(max = 255) String adresse,
        @NotBlank(message = "La ville est obligatoire")
        @Size(max = 100) String ville,
        @Size(max = 20) String telephone,
        @Size(max = 500) String description
) {}
