package com.barberflow.authservice.controllers;

import com.barberflow.authservice.dtos.JwtResponseDTO;
import com.barberflow.authservice.dtos.SigninRequestDTO;
import com.barberflow.authservice.dtos.SignupRequestDTO;
import com.barberflow.authservice.dtos.UtilisateurDTO;
import com.barberflow.authservice.services.IServiceAuth;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/** Via la Gateway : http://localhost:8080/auth-service/api/auth/... */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IServiceAuth serviceAuth;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurDTO signup(@Valid @RequestBody SignupRequestDTO request) {
        return serviceAuth.signup(request);
    }

    @PostMapping("/signin")
    public JwtResponseDTO signin(@Valid @RequestBody SigninRequestDTO request) {
        return serviceAuth.signin(request);
    }

    // Route protégée : Spring Security a déjà vérifié le JWT et nous le fournit
    @GetMapping("/me")
    public UtilisateurDTO me(@AuthenticationPrincipal Jwt jwt) {
        return serviceAuth.utilisateurConnecte(jwt.getSubject());
    }
}
