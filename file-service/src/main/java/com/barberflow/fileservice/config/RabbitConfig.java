package com.barberflow.fileservice.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration RabbitMQ côté PRODUCTEUR.
 * file-service publie dans un exchange de type « topic » ; il ne connaît pas les consommateurs.
 * C'est notification-service qui crée sa file et la relie à l'exchange (clé « ticket.# »).
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "barberflow.tickets";

    @Bean
    public TopicExchange ticketsExchange() {
        // durable = true : l'exchange survit au redémarrage de RabbitMQ
        return new TopicExchange(EXCHANGE, true, false);
    }

    // Les messages sont envoyés en JSON (lisible dans l'interface de RabbitMQ) au lieu
    // de la sérialisation Java binaire. Spring Boot branche ce bean sur le RabbitTemplate.
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
