package com.barberflow.salonservice.services;

import com.barberflow.salonservice.dtos.PrestationDTO;
import com.barberflow.salonservice.dtos.PrestationRequestDTO;
import com.barberflow.salonservice.entities.Prestation;
import com.barberflow.salonservice.entities.Salon;
import com.barberflow.salonservice.exceptions.RegleMetierException;
import com.barberflow.salonservice.exceptions.RessourceIntrouvableException;
import com.barberflow.salonservice.mappers.SalonMapper;
import com.barberflow.salonservice.repositories.PrestationRepository;
import com.barberflow.salonservice.repositories.SalonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Couche métier du catalogue : vérifie le salon et l'unicité du nom dans le salon. */
@Service
@RequiredArgsConstructor
@Transactional
public class ServicePrestation implements IServicePrestation {

    private final PrestationRepository prestationRepository;
    private final SalonRepository salonRepository;
    private final SalonMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<PrestationDTO> listerParSalon(Long salonId) {
        return prestationRepository.findBySalonIdAndActifTrue(salonId).stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PrestationDTO getPrestation(Long id) {
        return mapper.toDto(charger(id));
    }

    @Override
    public PrestationDTO creer(PrestationRequestDTO r) {
        Salon salon = chargerSalonActif(r.salonId());
        // Règle métier : un nom de prestation est unique à l'intérieur d'un salon
        if (prestationRepository.existsBySalonIdAndNom(r.salonId(), r.nom())) {
            throw new RegleMetierException("La prestation '" + r.nom() + "' existe déjà dans ce salon");
        }
        Prestation p = new Prestation();
        p.setSalon(salon);
        appliquer(p, r);
        p.setActif(true);
        return mapper.toDto(prestationRepository.save(p));
    }

    @Override
    public PrestationDTO modifier(Long id, PrestationRequestDTO r) {
        Prestation p = charger(id);
        if (!p.getSalon().getId().equals(r.salonId())) {
            throw new RegleMetierException("Une prestation ne peut pas changer de salon");
        }
        // Le nom ne doit pas entrer en conflit avec une autre prestation du même salon
        if (!p.getNom().equals(r.nom()) && prestationRepository.existsBySalonIdAndNom(r.salonId(), r.nom())) {
            throw new RegleMetierException("La prestation '" + r.nom() + "' existe déjà dans ce salon");
        }
        appliquer(p, r);
        return mapper.toDto(p);
    }

    @Override
    public void desactiver(Long id) {
        charger(id).setActif(false);
    }

    private Prestation charger(Long id) {
        return prestationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Prestation introuvable : " + id));
    }

    private Salon chargerSalonActif(Long salonId) {
        Salon salon = salonRepository.findById(salonId)
                .orElseThrow(() -> new RessourceIntrouvableException("Salon introuvable : " + salonId));
        if (!salon.getActif()) {
            throw new RegleMetierException("Le salon " + salonId + " est désactivé");
        }
        return salon;
    }

    private void appliquer(Prestation p, PrestationRequestDTO r) {
        p.setNom(r.nom());
        p.setCategorie(r.categorie());
        p.setPrix(r.prix());
        p.setDureeMinutes(r.dureeMinutes());
    }
}
