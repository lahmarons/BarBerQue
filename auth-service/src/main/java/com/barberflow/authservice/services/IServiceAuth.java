package com.barberflow.authservice.services;

import com.barberflow.authservice.dtos.JwtResponseDTO;
import com.barberflow.authservice.dtos.SigninRequestDTO;
import com.barberflow.authservice.dtos.SignupRequestDTO;
import com.barberflow.authservice.dtos.UtilisateurDTO;

public interface IServiceAuth {
    UtilisateurDTO signup(SignupRequestDTO request);
    JwtResponseDTO signin(SigninRequestDTO request);
    UtilisateurDTO utilisateurConnecte(String email);
}
