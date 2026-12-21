package com.barberflow.notificationservice.repositories;

import com.barberflow.notificationservice.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Notifications d'un ticket, affichées sur le téléphone du client
    List<Notification> findByCodeSuiviOrderByDateCreationDesc(String codeSuivi);

    // Historique d'un salon (vue administrateur)
    List<Notification> findBySalonIdOrderByDateCreationDesc(Long salonId);
}
