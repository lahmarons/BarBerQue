package com.barberflow.salonservice.repositories;

import com.barberflow.salonservice.entities.Salon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Accès aux données des salons.
 * Spring Data génère l'implémentation à partir du nom des méthodes.
 */
public interface SalonRepository extends JpaRepository<Salon, Long> {

    // Les salons actifs uniquement (suppression logique)
    List<Salon> findByActifTrue();
}
