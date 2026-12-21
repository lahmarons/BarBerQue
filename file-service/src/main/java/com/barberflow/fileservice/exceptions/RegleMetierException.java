package com.barberflow.fileservice.exceptions;

/** Règle métier violée (HTTP 409). */
public class RegleMetierException extends RuntimeException {
    public RegleMetierException(String message) {
        super(message);
    }
}
