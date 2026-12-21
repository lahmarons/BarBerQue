package com.barberflow.authservice.dtos;

/**
 * Réponse de la connexion. Le client renvoie accessToken dans l'en-tête
 * « Authorization: Bearer <token> » à chaque appel d'une route protégée.
 */
public record JwtResponseDTO(
        String accessToken,
        String tokenType,
        long expiresIn,
        UtilisateurDTO utilisateur
) {}
