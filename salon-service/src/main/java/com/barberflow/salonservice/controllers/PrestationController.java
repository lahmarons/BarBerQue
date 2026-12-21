package com.barberflow.salonservice.controllers;

import com.barberflow.salonservice.dtos.PrestationDTO;
import com.barberflow.salonservice.dtos.PrestationRequestDTO;
import com.barberflow.salonservice.services.IServicePrestation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** API REST du catalogue des prestations. */
@RestController
@RequestMapping("/api/prestations")
@RequiredArgsConstructor
public class PrestationController {

    private final IServicePrestation servicePrestation;

    // Appelé par file-service (OpenFeign) pour récupérer prix et durée d'une prestation
    @GetMapping("/{id}")
    public PrestationDTO get(@PathVariable Long id) {
        return servicePrestation.getPrestation(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrestationDTO creer(@Valid @RequestBody PrestationRequestDTO request) {
        return servicePrestation.creer(request);
    }

    @PutMapping("/{id}")
    public PrestationDTO modifier(@PathVariable Long id, @Valid @RequestBody PrestationRequestDTO request) {
        return servicePrestation.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactiver(@PathVariable Long id) {
        servicePrestation.desactiver(id);
    }
}
