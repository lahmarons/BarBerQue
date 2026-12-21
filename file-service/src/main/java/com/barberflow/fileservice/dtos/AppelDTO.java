package com.barberflow.fileservice.dtos;

/** Ligne « Ticket #12 → fauteuil 3 » affichée sur l'écran TV. */
public record AppelDTO(
        Integer numero,
        String clientPrenom,
        Integer numeroFauteuil,
        String barbierPrenom
) {}
