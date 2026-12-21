package com.barberflow.authservice.enums;

/**
 * Rôles de l'application. Ils sont placés dans le JWT (claim « role »)
 * et la Gateway s'en sert pour autoriser ou refuser l'accès aux routes.
 */
public enum Role {
    ADMIN,   // gère les salons, barbiers, prestations et consulte les notifications
    BARBIER  // appelle les clients et gère sa file
}
