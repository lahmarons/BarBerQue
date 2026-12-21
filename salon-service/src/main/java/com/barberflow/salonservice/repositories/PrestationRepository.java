package com.barberflow.salonservice.repositories;

import com.barberflow.salonservice.entities.Prestation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Accès aux données des prestations (catalogue de chaque salon).
 */
public interface PrestationRepository extends JpaRepository<Prestation, Long> {

    // Catalogue actif d'un salon (affiché sur la borne)
    List<Prestation> findBySalonIdAndActifTrue(Long salonId);

    // Vérifie la contrainte « nom unique par salon » avant d'insérer,
    // pour renvoyer un message clair plutôt qu'une erreur SQL
    boolean existsBySalonIdAndNom(Long salonId, String nom);
}
