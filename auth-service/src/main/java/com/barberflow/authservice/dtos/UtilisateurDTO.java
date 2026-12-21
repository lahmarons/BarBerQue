package com.barberflow.authservice.dtos;

import com.barberflow.authservice.enums.Role;

/** Utilisateur renvoyé par l'API : le mot de passe haché n'est jamais exposé. */
public record UtilisateurDTO(
        Long id,
        String nom,
        String email,
        Role role,
        Long salonId,
        Long barbierId
) {}
