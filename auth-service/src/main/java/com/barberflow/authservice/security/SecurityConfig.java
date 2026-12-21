package com.barberflow.authservice.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Configuration de sécurité du microservice auth-service.
 *  - /api/auth/signup et /api/auth/signin sont publics ;
 *  - les autres routes (ex. /api/auth/me) exigent un JWT valide ;
 *  - API sans état (STATELESS) : aucune session serveur, tout est dans le JWT.
 * Signature HMAC-SHA256 (HS256) avec une clé secrète partagée avec la Gateway.
 */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // pas de formulaire ni de cookie de session : la protection CSRF est inutile
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/signup", "/api/auth/signin", "/error").permitAll()
                        .anyRequest().authenticated())
                // les routes protégées de ce service vérifient elles-mêmes le JWT
                .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()));
        return http.build();
    }

    /** BCrypt : hachage lent et salé, recommandé pour les mots de passe. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Clé HMAC construite à partir du secret ; HS256 exige au moins 256 bits (32 caractères). */
    @Bean
    public SecretKey jwtSecretKey(JwtProperties props) {
        if (props.secret() == null || props.secret().length() < 32) {
            throw new IllegalStateException("La variable d'environnement JWT_SECRET doit contenir au moins 32 caractères");
        }
        return new SecretKeySpec(props.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    /** Signe les JWT (bibliothèque Nimbus intégrée à Spring Security). */
    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    /** Vérifie la signature et l'expiration des JWT reçus (route /api/auth/me). */
    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
        return NimbusJwtDecoder.withSecretKey(jwtSecretKey).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
