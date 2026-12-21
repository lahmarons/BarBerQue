package com.barberflow.fileservice.services;

import com.barberflow.fileservice.dtos.EtatSalonDTO;
import com.barberflow.fileservice.dtos.TicketRequestDTO;
import com.barberflow.fileservice.dtos.TicketResponseDTO;
import com.barberflow.fileservice.enums.StatutTicket;

import java.util.List;

/** Contrat de la couche métier de la file d'attente. */
public interface IServiceTicket {
    // Côté client (borne et téléphone)
    TicketResponseDTO prendreTicket(TicketRequestDTO request);
    TicketResponseDTO suivreTicket(String codeSuivi);
    TicketResponseDTO annulerTicket(String codeSuivi);
    EtatSalonDTO etatSalon(Long salonId);

    // Côté barbier
    TicketResponseDTO appelerSuivant(Long barbierId);
    TicketResponseDTO demarrer(Long ticketId);
    TicketResponseDTO terminer(Long ticketId);
    TicketResponseDTO marquerAbsent(Long ticketId);
    List<TicketResponseDTO> listerParSalon(Long salonId, StatutTicket statut);

    // Tâche planifiée
    int marquerAbsentsAutomatiquement(int delaiMinutes);
}
