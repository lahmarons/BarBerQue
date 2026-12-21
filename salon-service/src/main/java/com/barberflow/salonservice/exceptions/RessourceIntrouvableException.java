package com.barberflow.salonservice.exceptions;

/** Levée quand une ressource demandée n'existe pas (traduite en HTTP 404). */
public class RessourceIntrouvableException extends RuntimeException {
    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
