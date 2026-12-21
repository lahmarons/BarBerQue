package com.barberflow.fileservice.dtos;

import java.util.List;

/** Vue d'ensemble du salon : cartes des barbiers, file commune et clients appelés. */
public record EtatSalonDTO(
        Long salonId,
        List<EtatBarbierDTO> barbiers,
        int clientsPremierDisponible,
        List<AppelDTO> appelsEnCours
) {}
