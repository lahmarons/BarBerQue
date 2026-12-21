package com.barberflow.fileservice.exceptions;

/** salon-service injoignable (HTTP 503). */
public class ServiceIndisponibleException extends RuntimeException {
    public ServiceIndisponibleException(String message) {
        super(message);
    }
}
