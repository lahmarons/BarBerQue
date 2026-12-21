package com.barberflow.notificationservice.services;

import com.barberflow.notificationservice.dtos.NotificationDTO;
import com.barberflow.notificationservice.dtos.TicketEvenementDTO;

import java.util.List;

public interface IServiceNotification {
    void traiter(TicketEvenementDTO evenement);
    List<NotificationDTO> parCodeSuivi(String codeSuivi);
    List<NotificationDTO> parSalon(Long salonId);
    NotificationDTO marquerLue(Long id);
}
