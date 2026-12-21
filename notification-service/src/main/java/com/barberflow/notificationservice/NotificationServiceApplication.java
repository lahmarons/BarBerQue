package com.barberflow.notificationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * notification-service : CONSOMMATEUR RabbitMQ.
 * Il reçoit les événements de file-service, enregistre une notification
 * et l'envoie par email au client quand une adresse a été fournie.
 */
@SpringBootApplication
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
