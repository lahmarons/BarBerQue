package com.barberflow.notificationservice.listeners;

import com.barberflow.notificationservice.config.RabbitConfig;
import com.barberflow.notificationservice.dtos.TicketEvenementDTO;
import com.barberflow.notificationservice.services.IServiceNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * CONSOMMATEUR RabbitMQ : cette méthode est appelée pour chaque message arrivé
 * dans la file notification.tickets. Le JSON est converti en TicketEvenementDTO.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TicketEvenementListener {

    private final IServiceNotification serviceNotification;

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void recevoir(TicketEvenementDTO evenement) {
        log.info("Événement reçu : {} (ticket #{})", evenement.type(), evenement.numero());
        serviceNotification.traiter(evenement);
    }
}
