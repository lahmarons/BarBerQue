package com.barberflow.salonservice.exceptions;

/** Levée quand une règle métier est violée (traduite en HTTP 409 Conflict). */
public class RegleMetierException extends RuntimeException {
    public RegleMetierException(String message) {
        super(message);
    }
}
