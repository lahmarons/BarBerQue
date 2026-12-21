package com.barberflow.salonservice.dtos;

/**
 * DTO renvoyé par l'API pour un salon.
 * Pattern DTO : la couche présentation ne manipule jamais directement l'entité JPA.
 */
public record SalonDTO(
        Long id,
        String nom,
        String adresse,
        String ville,
        String telephone,
        String description,
        Boolean actif
) {}
