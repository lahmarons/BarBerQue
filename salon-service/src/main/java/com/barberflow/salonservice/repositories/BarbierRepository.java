package com.barberflow.salonservice.repositories;

import com.barberflow.salonservice.entities.Barbier;
import com.barberflow.salonservice.enums.StatutBarbier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Accès aux données des barbiers.
 */
public interface BarbierRepository extends JpaRepository<Barbier, Long> {

    // Équipe active d'un salon (cartes des barbiers sur la borne)
    List<Barbier> findBySalonIdAndActifTrue(Long salonId);

    // Barbiers d'un salon ayant un statut donné (ex. DISPONIBLE)
    List<Barbier> findBySalonIdAndStatutAndActifTrue(Long salonId, StatutBarbier statut);

    // Barbiers d'un salon qui savent réaliser une prestation donnée.
    // « Prestations_Id » traverse la relation ManyToMany : le « _ » indique
    // à Spring qu'on descend dans la collection prestations, puis dans son id.
    // Utilisé pour le choix « premier barbier disponible ».
    List<Barbier> findBySalonIdAndPrestations_IdAndActifTrue(Long salonId, Long prestationId);

    // Vérifie la contrainte « fauteuil unique par salon » avant d'insérer
    boolean existsBySalonIdAndNumeroFauteuil(Long salonId, Integer numeroFauteuil);
}
