package com.barberflow.authservice.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Paramètres JWT lus dans config-repo/auth-service.yml (préfixe barberflow.jwt).
 * secret : clé partagée avec la Gateway, fournie par la variable d'environnement JWT_SECRET.
 */
@ConfigurationProperties(prefix = "barberflow.jwt")
public record JwtProperties(String secret, long expirationMinutes, String issuer) {}
