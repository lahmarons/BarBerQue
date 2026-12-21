package com.barberflow.fileservice.dtos;

/** Carte d'un barbier sur la borne / l'écran TV. */
public record EtatBarbierDTO(
        Long barbierId,
        String prenom,
        Integer numeroFauteuil,
        String statut,
        Integer ticketCourantNumero,
        int clientsEnAttente,
        int attenteEstimeeMinutes
) {}
