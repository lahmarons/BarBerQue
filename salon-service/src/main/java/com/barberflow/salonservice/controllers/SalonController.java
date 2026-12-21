package com.barberflow.salonservice.controllers;

import com.barberflow.salonservice.dtos.BarbierDTO;
import com.barberflow.salonservice.dtos.PrestationDTO;
import com.barberflow.salonservice.dtos.SalonDTO;
import com.barberflow.salonservice.dtos.SalonRequestDTO;
import com.barberflow.salonservice.services.IServiceBarbier;
import com.barberflow.salonservice.services.IServicePrestation;
import com.barberflow.salonservice.services.IServiceSalon;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST des salons (couche présentation : elle ne manipule que des DTO).
 * Via la Gateway : http://localhost:8080/salon-service/api/salons
 */
@RestController
@RequestMapping("/api/salons")
@RequiredArgsConstructor
public class SalonController {

    private final IServiceSalon serviceSalon;
    private final IServiceBarbier serviceBarbier;
    private final IServicePrestation servicePrestation;

    @GetMapping
    public List<SalonDTO> lister() {
        return serviceSalon.listerSalonsActifs();
    }

    @GetMapping("/{id}")
    public SalonDTO get(@PathVariable Long id) {
        return serviceSalon.getSalon(id);
    }

    // Équipe du salon : utilisé par la borne et par file-service (état de la file)
    @GetMapping("/{id}/barbiers")
    public List<BarbierDTO> barbiers(@PathVariable Long id) {
        return serviceBarbier.listerParSalon(id);
    }

    // Catalogue du salon affiché sur la borne
    @GetMapping("/{id}/prestations")
    public List<PrestationDTO> prestations(@PathVariable Long id) {
        return servicePrestation.listerParSalon(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SalonDTO creer(@Valid @RequestBody SalonRequestDTO request) {
        return serviceSalon.creer(request);
    }

    @PutMapping("/{id}")
    public SalonDTO modifier(@PathVariable Long id, @Valid @RequestBody SalonRequestDTO request) {
        return serviceSalon.modifier(id, request);
    }

    // Suppression logique (le salon est désactivé, pas effacé)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactiver(@PathVariable Long id) {
        serviceSalon.desactiver(id);
    }
}
