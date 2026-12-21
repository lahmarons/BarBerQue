package com.barberflow.salonservice.dtos;

import com.barberflow.salonservice.enums.CategoriePrestation;

import java.math.BigDecimal;

/**
 * DTO d'une prestation. On expose salonId (et non l'objet Salon)
 * pour éviter de sérialiser tout le graphe d'objets.
 */
public record PrestationDTO(
        Long id,
        Long salonId,
        String nom,
        CategoriePrestation categorie,
        BigDecimal prix,
        Integer dureeMinutes,
        Boolean actif
) {}
