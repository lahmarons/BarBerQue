package com.barberflow.gatewayservice.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Sécurité centralisée dans la Gateway (point d'entrée unique de l'application).
 *
 * 1) La Gateway vérifie la signature et l'expiration du JWT avec la même clé secrète
 *    qu'auth-service (HS256) : aucun appel à auth-service n'est nécessaire.
 * 2) Le claim « role » du JWT devient une autorité Spring (ROLE_ADMIN, ROLE_BARBIER).
 * 3) Chaque route est publique ou réservée à un rôle.
 *
 * Les chemins commencent par le nom du service, car le routage est dynamique
 * (discovery locator) : /salon-service/api/... -> salon-service /api/...
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(ex -> ex
                        // ----- Public -----
                        // inscription et connexion
                        .pathMatchers("/auth-service/api/auth/signup", "/auth-service/api/auth/signin").permitAll()
                        // borne : catalogue, équipe et informations des salons (lecture seule)
                        .pathMatchers(HttpMethod.GET, "/salon-service/api/**").permitAll()
                        // borne : prendre un ticket ; téléphone : suivre / annuler son ticket
                        .pathMatchers(HttpMethod.POST, "/file-service/api/tickets").permitAll()
                        .pathMatchers("/file-service/api/tickets/suivi/**").permitAll()
                        // écran TV et cartes des barbiers sur la borne
                        .pathMatchers(HttpMethod.GET, "/file-service/api/tickets/salons/*/etat").permitAll()
                        // téléphone du client : ses notifications
                        .pathMatchers(HttpMethod.GET, "/notification-service/api/notifications/suivi/**").permitAll()

                        // ----- Réservé à l'administrateur -----
                        // création / modification des salons, barbiers, prestations
                        .pathMatchers("/salon-service/api/**").hasRole("ADMIN")
                        .pathMatchers("/notification-service/api/**").hasRole("ADMIN")

                        // ----- Barbiers (et administrateur) -----
                        .pathMatchers("/file-service/api/tickets/**").hasAnyRole("BARBIER", "ADMIN")

                        // tout le reste (ex. /auth-service/api/auth/me) : simplement connecté
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertisseurRoles())))
                .build();
    }

    /** Vérification des JWT : signature HMAC-SHA256 avec le secret partagé. */
    @Bean
    public ReactiveJwtDecoder reactiveJwtDecoder(@Value("${barberflow.jwt.secret}") String secret) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("La variable d'environnement JWT_SECRET doit contenir au moins 32 caractères");
        }
        SecretKey cle = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusReactiveJwtDecoder.withSecretKey(cle).macAlgorithm(MacAlgorithm.HS256).build();
    }

    /** Transforme le claim « role » (ex. "BARBIER") en autorité « ROLE_BARBIER ». */
    private ReactiveJwtAuthenticationConverterAdapter convertisseurRoles() {
        JwtGrantedAuthoritiesConverter autorites = new JwtGrantedAuthoritiesConverter();
        autorites.setAuthoritiesClaimName("role");
        autorites.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(autorites);
        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }
}
