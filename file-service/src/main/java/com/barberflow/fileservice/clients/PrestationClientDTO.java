package com.barberflow.fileservice.clients;

import java.math.BigDecimal;

/** Copie locale du PrestationDTO de salon-service. */
public record PrestationClientDTO(
        Long id,
        Long salonId,
        String nom,
        String categorie,
        BigDecimal prix,
        Integer dureeMinutes,
        Boolean actif
) {}
