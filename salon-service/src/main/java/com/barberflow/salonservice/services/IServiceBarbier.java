package com.barberflow.salonservice.services;

import com.barberflow.salonservice.dtos.BarbierDTO;
import com.barberflow.salonservice.dtos.BarbierRequestDTO;
import com.barberflow.salonservice.enums.StatutBarbier;

import java.util.List;

/** Contrat de la couche métier pour les barbiers. */
public interface IServiceBarbier {
    List<BarbierDTO> listerParSalon(Long salonId);
    BarbierDTO getBarbier(Long id);
    List<BarbierDTO> listerEligibles(Long salonId, Long prestationId);
    BarbierDTO creer(BarbierRequestDTO request);
    BarbierDTO modifier(Long id, BarbierRequestDTO request);
    BarbierDTO changerStatut(Long id, StatutBarbier statut);
    void desactiver(Long id);
}
