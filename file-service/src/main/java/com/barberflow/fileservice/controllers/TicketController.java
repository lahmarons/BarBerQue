package com.barberflow.fileservice.controllers;

import com.barberflow.fileservice.dtos.EtatSalonDTO;
import com.barberflow.fileservice.dtos.TicketRequestDTO;
import com.barberflow.fileservice.dtos.TicketResponseDTO;
import com.barberflow.fileservice.enums.StatutTicket;
import com.barberflow.fileservice.services.IServiceTicket;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API de la file d'attente. Via la Gateway : http://localhost:8080/file-service/api/tickets
 * Routes publiques (borne, téléphone, écran TV) et routes réservées aux barbiers :
 * la séparation est faite par la Gateway grâce au JWT.
 */
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final IServiceTicket serviceTicket;

    // ---------- Public : borne, téléphone du client, écran TV ----------

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponseDTO prendreTicket(@Valid @RequestBody TicketRequestDTO request) {
        return serviceTicket.prendreTicket(request);
    }

    @GetMapping("/suivi/{codeSuivi}")
    public TicketResponseDTO suivre(@PathVariable String codeSuivi) {
        return serviceTicket.suivreTicket(codeSuivi);
    }

    @DeleteMapping("/suivi/{codeSuivi}")
    public TicketResponseDTO annuler(@PathVariable String codeSuivi) {
        return serviceTicket.annulerTicket(codeSuivi);
    }

    @GetMapping("/salons/{salonId}/etat")
    public EtatSalonDTO etat(@PathVariable Long salonId) {
        return serviceTicket.etatSalon(salonId);
    }

    // ---------- Barbiers (JWT requis à la Gateway) ----------

    @GetMapping("/salons/{salonId}")
    public List<TicketResponseDTO> lister(@PathVariable Long salonId,
                                          @RequestParam(required = false) StatutTicket statut) {
        return serviceTicket.listerParSalon(salonId, statut);
    }

    @PostMapping("/barbiers/{barbierId}/suivant")
    public TicketResponseDTO appelerSuivant(@PathVariable Long barbierId) {
        return serviceTicket.appelerSuivant(barbierId);
    }

    @PutMapping("/{id}/demarrer")
    public TicketResponseDTO demarrer(@PathVariable Long id) {
        return serviceTicket.demarrer(id);
    }

    @PutMapping("/{id}/terminer")
    public TicketResponseDTO terminer(@PathVariable Long id) {
        return serviceTicket.terminer(id);
    }

    @PutMapping("/{id}/absent")
    public TicketResponseDTO absent(@PathVariable Long id) {
        return serviceTicket.marquerAbsent(id);
    }
}
