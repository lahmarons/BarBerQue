package com.barberflow.authservice.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Inscription d'un barbier. Le rôle n'est PAS choisi par l'utilisateur :
 * toute inscription crée un compte BARBIER (un ADMIN ne peut pas s'auto-créer).
 */
public record SignupRequestDTO(
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String nom,
        @NotBlank(message = "L'email est obligatoire") @Email(message = "Email invalide") @Size(max = 150) String email,
        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères") String motDePasse,
        Long salonId,
        Long barbierId
) {}
