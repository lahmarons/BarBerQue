package com.barberflow.notificationservice.controllers;

import com.barberflow.notificationservice.dtos.NotificationDTO;
import com.barberflow.notificationservice.services.IServiceNotification;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API des notifications. Via la Gateway : http://localhost:8080/notification-service/api/notifications */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final IServiceNotification serviceNotification;

    // Public : la page de suivi du client affiche ses notifications
    @GetMapping("/suivi/{codeSuivi}")
    public List<NotificationDTO> parCodeSuivi(@PathVariable String codeSuivi) {
        return serviceNotification.parCodeSuivi(codeSuivi);
    }

    // Administrateur : historique des notifications d'un salon
    @GetMapping("/salons/{salonId}")
    public List<NotificationDTO> parSalon(@PathVariable Long salonId) {
        return serviceNotification.parSalon(salonId);
    }

    @PutMapping("/{id}/lue")
    public NotificationDTO marquerLue(@PathVariable Long id) {
        return serviceNotification.marquerLue(id);
    }
}
