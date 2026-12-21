package com.barberflow.salonservice.services;

import com.barberflow.salonservice.dtos.SalonDTO;
import com.barberflow.salonservice.dtos.SalonRequestDTO;

import java.util.List;

/** Contrat de la couche métier pour les salons. */
public interface IServiceSalon {
    List<SalonDTO> listerSalonsActifs();
    SalonDTO getSalon(Long id);
    SalonDTO creer(SalonRequestDTO request);
    SalonDTO modifier(Long id, SalonRequestDTO request);
    void desactiver(Long id);
}
