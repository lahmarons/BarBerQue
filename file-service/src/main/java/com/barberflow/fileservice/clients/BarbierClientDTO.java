package com.barberflow.fileservice.clients;

import java.util.Set;

/**
 * Copie locale du BarbierDTO de salon-service : chaque microservice possède ses propres
 * classes, aucun code n'est partagé. Le statut est reçu sous forme de texte.
 */
public record BarbierClientDTO(
        Long id,
        Long salonId,
        String nom,
        String prenom,
        Integer numeroFauteuil,
        String photoUrl,
        String statut,
        Boolean actif,
        Set<Long> prestationIds
) {
    /** Un barbier en pause ou absent ne reçoit pas de nouveaux clients. */
    public boolean peutRecevoirDesClients() {
        return Boolean.TRUE.equals(actif) && !"PAUSE".equals(statut) && !"ABSENT".equals(statut);
    }
}
