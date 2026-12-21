package com.barberflow.salonservice.controllers;

import com.barberflow.salonservice.dtos.BarbierDTO;
import com.barberflow.salonservice.dtos.BarbierRequestDTO;
import com.barberflow.salonservice.dtos.StatutBarbierRequestDTO;
import com.barberflow.salonservice.services.IServiceBarbier;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API REST des barbiers. */
@RestController
@RequestMapping("/api/barbiers")
@RequiredArgsConstructor
public class BarbierController {

    private final IServiceBarbier serviceBarbier;

    // Appelé par file-service (OpenFeign) : vérification d'existence et de compétences
    @GetMapping("/{id}")
    public BarbierDTO get(@PathVariable Long id) {
        return serviceBarbier.getBarbier(id);
    }

    // Barbiers d'un salon capables de réaliser une prestation (choix « premier disponible »)
    @GetMapping("/eligibles")
    public List<BarbierDTO> eligibles(@RequestParam Long salonId, @RequestParam Long prestationId) {
        return serviceBarbier.listerEligibles(salonId, prestationId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BarbierDTO creer(@Valid @RequestBody BarbierRequestDTO request) {
        return serviceBarbier.creer(request);
    }

    @PutMapping("/{id}")
    public BarbierDTO modifier(@PathVariable Long id, @Valid @RequestBody BarbierRequestDTO request) {
        return serviceBarbier.modifier(id, request);
    }

    // DISPONIBLE / OCCUPE / PAUSE / ABSENT ; aussi appelé par file-service quand un client est appelé
    @PutMapping("/{id}/statut")
    public BarbierDTO changerStatut(@PathVariable Long id, @Valid @RequestBody StatutBarbierRequestDTO request) {
        return serviceBarbier.changerStatut(id, request.statut());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactiver(@PathVariable Long id) {
        serviceBarbier.desactiver(id);
    }
}
