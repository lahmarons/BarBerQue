package com.barberflow.salonservice.services;

import com.barberflow.salonservice.dtos.PrestationDTO;
import com.barberflow.salonservice.dtos.PrestationRequestDTO;

import java.util.List;

/** Contrat de la couche métier pour le catalogue des prestations. */
public interface IServicePrestation {
    List<PrestationDTO> listerParSalon(Long salonId);
    PrestationDTO getPrestation(Long id);
    PrestationDTO creer(PrestationRequestDTO request);
    PrestationDTO modifier(Long id, PrestationRequestDTO request);
    void desactiver(Long id);
}
