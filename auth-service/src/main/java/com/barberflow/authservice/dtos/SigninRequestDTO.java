package com.barberflow.authservice.dtos;

import jakarta.validation.constraints.NotBlank;

/** Identifiants envoyés à la connexion. */
public record SigninRequestDTO(
        @NotBlank(message = "L'email est obligatoire") String email,
        @NotBlank(message = "Le mot de passe est obligatoire") String motDePasse
) {}
