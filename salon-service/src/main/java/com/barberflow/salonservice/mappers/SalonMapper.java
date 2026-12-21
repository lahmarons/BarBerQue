package com.barberflow.salonservice.mappers;

import com.barberflow.salonservice.dtos.BarbierDTO;
import com.barberflow.salonservice.dtos.PrestationDTO;
import com.barberflow.salonservice.dtos.SalonDTO;
import com.barberflow.salonservice.entities.Barbier;
import com.barberflow.salonservice.entities.Prestation;
import com.barberflow.salonservice.entities.Salon;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Conversion entité -> DTO (pattern DTO entre la couche métier et la couche présentation).
 * Les méthodes doivent être appelées à l'intérieur d'une transaction,
 * car elles lisent des relations LAZY (salon, prestations).
 */
@Component
public class SalonMapper {

    public SalonDTO toDto(Salon s) {
        return new SalonDTO(s.getId(), s.getNom(), s.getAdresse(), s.getVille(),
                s.getTelephone(), s.getDescription(), s.getActif());
    }

    public PrestationDTO toDto(Prestation p) {
        return new PrestationDTO(p.getId(), p.getSalon().getId(), p.getNom(), p.getCategorie(),
                p.getPrix(), p.getDureeMinutes(), p.getActif());
    }

    public BarbierDTO toDto(Barbier b) {
        // On ne renvoie que les identifiants des prestations : léger et sans boucle JSON
        Set<Long> prestationIds = b.getPrestations().stream()
                .map(Prestation::getId)
                .collect(Collectors.toSet());
        return new BarbierDTO(b.getId(), b.getSalon().getId(), b.getNom(), b.getPrenom(),
                b.getNumeroFauteuil(), b.getPhotoUrl(), b.getStatut(), b.getActif(), prestationIds);
    }
}
