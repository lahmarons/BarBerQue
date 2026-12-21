package com.barberflow.authservice.exceptions;

/** Règle métier violée, par exemple un email déjà utilisé (HTTP 409). */
public class RegleMetierException extends RuntimeException {
    public RegleMetierException(String message) {
        super(message);
    }
}
