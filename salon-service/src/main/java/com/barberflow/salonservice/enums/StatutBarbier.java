package com.barberflow.salonservice.enums;

/** État d'un barbier, utilisé par file-service pour savoir s'il peut prendre un client. */
public enum StatutBarbier {
    DISPONIBLE,  // libre, peut appeler le client suivant
    OCCUPE,      // en train de servir un client
    PAUSE,       // momentanément indisponible
    ABSENT       // pas présent aujourd'hui
}