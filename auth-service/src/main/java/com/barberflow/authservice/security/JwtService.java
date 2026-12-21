package com.barberflow.authservice.security;

import com.barberflow.authservice.entities.Utilisateur;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Génération des JWT.
 * Un JWT = en-tête (algorithme) . contenu (claims) . signature, encodés en Base64URL.
 * La signature HS256 garantit que le contenu n'a pas été modifié : la Gateway, qui connaît
 * le même secret, peut vérifier le token sans appeler auth-service.
 */
@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties props;

    public String generer(Utilisateur u) {
        Instant maintenant = Instant.now();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(props.issuer())                                         // qui a émis le token
                .subject(u.getEmail())                                          // à qui il appartient
                .issuedAt(maintenant)
                .expiresAt(maintenant.plus(props.expirationMinutes(), ChronoUnit.MINUTES))
                .claim("role", u.getRole().name())                              // lu par la Gateway
                .claim("userId", u.getId())
                .claim("nom", u.getNom());
        // informations utiles au front d'un barbier (ajoutées seulement si elles existent)
        if (u.getSalonId() != null) {
            claims.claim("salonId", u.getSalonId());
        }
        if (u.getBarbierId() != null) {
            claims.claim("barbierId", u.getBarbierId());
        }
        JwsHeader entete = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(entete, claims.build())).getTokenValue();
    }

    public long dureeValiditeSecondes() {
        return props.expirationMinutes() * 60;
    }
}
