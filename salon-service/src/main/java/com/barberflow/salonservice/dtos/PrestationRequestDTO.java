package com.barberflow.salonservice.dtos;

import com.barberflow.salonservice.enums.CategoriePrestation;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Données reçues pour créer ou modifier une prestation. */
public record PrestationRequestDTO(
        @NotNull(message = "Le salon est obligatoire") Long salonId,
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String nom,
        @NotNull(message = "La catégorie est obligatoire") CategoriePrestation categorie,
        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0.0", message = "Le prix doit être positif") BigDecimal prix,
        @NotNull(message = "La durée est obligatoire")
        @Positive(message = "La durée doit être supérieure à 0") Integer dureeMinutes
) {}
