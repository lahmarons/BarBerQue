package com.barberflow.authservice.exceptions;

/** Email ou mot de passe incorrect, ou compte désactivé (HTTP 401). */
public class IdentifiantsInvalidesException extends RuntimeException {
    public IdentifiantsInvalidesException(String message) {
        super(message);
    }
}
