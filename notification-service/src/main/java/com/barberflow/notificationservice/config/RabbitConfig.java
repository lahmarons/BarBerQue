package com.barberflow.notificationservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration RabbitMQ côté CONSOMMATEUR.
 *
 *   file-service --(ticket.xxx)--> [exchange barberflow.tickets] --(ticket.#)--> [file notification.tickets] --> ce service
 *
 * Le consommateur déclare sa propre file et la relie à l'exchange : on peut ajouter
 * d'autres consommateurs plus tard (statistiques...) sans modifier file-service.
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "barberflow.tickets";
    public static final String QUEUE = "notification.tickets";
    // « # » = n'importe quelle suite de mots : reçoit ticket.ticket_cree, ticket.client_appele...
    public static final String CLE_LIAISON = "ticket.#";

    @Bean
    public TopicExchange ticketsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    // durable : les messages en attente survivent à un redémarrage de RabbitMQ
    @Bean
    public Queue notificationQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public Binding liaison(Queue notificationQueue, TopicExchange ticketsExchange) {
        return BindingBuilder.bind(notificationQueue).to(ticketsExchange).with(CLE_LIAISON);
    }

    /**
     * Désérialisation JSON. Le message contient le nom de classe Java de file-service,
     * qui n'existe pas ici : on demande donc au convertisseur d'utiliser le type
     * du paramètre de la méthode @RabbitListener (TicketEvenementDTO).
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
}
