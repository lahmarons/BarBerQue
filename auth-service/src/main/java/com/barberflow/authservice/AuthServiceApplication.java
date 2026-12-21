package com.barberflow.authservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * auth-service : microservice de sécurité.
 * Il gère les comptes (ADMIN, BARBIER), l'inscription, la connexion
 * et génère les JWT que la Gateway vérifie pour protéger les autres microservices.
 */
@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
