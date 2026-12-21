package com.barberflow.authservice.services;

import com.barberflow.authservice.dtos.JwtResponseDTO;
import com.barberflow.authservice.dtos.SigninRequestDTO;
import com.barberflow.authservice.dtos.SignupRequestDTO;
import com.barberflow.authservice.dtos.UtilisateurDTO;
import com.barberflow.authservice.entities.Utilisateur;
import com.barberflow.authservice.enums.Role;
import com.barberflow.authservice.exceptions.IdentifiantsInvalidesException;
import com.barberflow.authservice.exceptions.RegleMetierException;
import com.barberflow.authservice.repositories.UtilisateurRepository;
import com.barberflow.authservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Inscription et connexion.
 *  - signup : le mot de passe est haché avec BCrypt avant d'être enregistré ;
 *  - signin : on compare le mot de passe saisi au hash, puis on génère un JWT.
 * Le message d'erreur est volontairement le même si l'email ou le mot de passe est faux,
 * pour ne pas révéler quels emails existent.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ServiceAuth implements IServiceAuth {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public UtilisateurDTO signup(SignupRequestDTO r) {
        String email = r.email().trim().toLowerCase(Locale.ROOT);
        if (utilisateurRepository.existsByEmail(email)) {
            throw new RegleMetierException("Un compte existe déjà avec l'email " + email);
        }
        Utilisateur u = new Utilisateur();
        u.setNom(r.nom());
        u.setEmail(email);
        u.setMotDePasse(passwordEncoder.encode(r.motDePasse())); // jamais en clair
        u.setRole(Role.BARBIER);                                 // un ADMIN ne s'inscrit pas lui-même
        u.setSalonId(r.salonId());
        u.setBarbierId(r.barbierId());
        u.setActif(true);
        u.setDateCreation(LocalDateTime.now());
        return versDto(utilisateurRepository.save(u));
    }

    @Override
    @Transactional(readOnly = true)
    public JwtResponseDTO signin(SigninRequestDTO r) {
        Utilisateur u = utilisateurRepository.findByEmail(r.email().trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IdentifiantsInvalidesException("Email ou mot de passe incorrect"));
        if (!passwordEncoder.matches(r.motDePasse(), u.getMotDePasse())) {
            throw new IdentifiantsInvalidesException("Email ou mot de passe incorrect");
        }
        if (!Boolean.TRUE.equals(u.getActif())) {
            throw new IdentifiantsInvalidesException("Ce compte est désactivé");
        }
        String token = jwtService.generer(u);
        return new JwtResponseDTO(token, "Bearer", jwtService.dureeValiditeSecondes(), versDto(u));
    }

    @Override
    @Transactional(readOnly = true)
    public UtilisateurDTO utilisateurConnecte(String email) {
        return utilisateurRepository.findByEmail(email).map(this::versDto)
                .orElseThrow(() -> new IdentifiantsInvalidesException("Utilisateur introuvable"));
    }

    private UtilisateurDTO versDto(Utilisateur u) {
        return new UtilisateurDTO(u.getId(), u.getNom(), u.getEmail(), u.getRole(), u.getSalonId(), u.getBarbierId());
    }
}
