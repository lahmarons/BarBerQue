package com.barberflow.fileservice.events;

import com.barberflow.fileservice.config.RabbitConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * PRODUCTEUR RabbitMQ.
 * La couche métier publie un événement Spring ; cette classe l'envoie à RabbitMQ
 * seulement APRÈS la validation (commit) de la transaction : on ne notifie jamais
 * un client pour un ticket qui n'a finalement pas été enregistré.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TicketEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publier(TicketEvenement evenement) {
        // TICKET_CREE -> « ticket.ticket_cree », CLIENT_APPELE -> « ticket.client_appele »...
        String cleRoutage = "ticket." + evenement.type().name().toLowerCase();
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, cleRoutage, evenement);
            log.info("Événement {} publié pour le ticket #{}", evenement.type(), evenement.numero());
        } catch (AmqpException e) {
            // RabbitMQ indisponible : le ticket reste valide, seule la notification est perdue
            log.error("Impossible de publier l'événement {} : {}", evenement.type(), e.getMessage());
        }
    }
}
