package com.barberflow.fileservice.events;

/** Types d'événements publiés sur RabbitMQ (la clé de routage en découle : ticket.cree, ...). */
public enum TypeEvenement {
    TICKET_CREE,
    CLIENT_APPELE,
    BIENTOT_VOTRE_TOUR
}
