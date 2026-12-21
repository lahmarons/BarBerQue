package com.barberflow.salonservice.dtos;

import com.barberflow.salonservice.enums.StatutBarbier;

import java.util.Set;

/**
 * DTO d'un barbier. prestationIds liste les prestations qu'il sait réaliser :
 * file-service s'en sert (via OpenFeign) pour vérifier qu'un client peut le choisir.
 */
public record BarbierDTO(
        Long id,
        Long salonId,
        String nom,
        String prenom,
        Integer numeroFauteuil,
        String photoUrl,
        StatutBarbier statut,
        Boolean actif,
        Set<Long> prestationIds
) {}
