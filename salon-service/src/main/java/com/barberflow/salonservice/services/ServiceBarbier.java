package com.barberflow.salonservice.services;

import com.barberflow.salonservice.dtos.BarbierDTO;
import com.barberflow.salonservice.dtos.BarbierRequestDTO;
import com.barberflow.salonservice.entities.Barbier;
import com.barberflow.salonservice.entities.Prestation;
import com.barberflow.salonservice.entities.Salon;
import com.barberflow.salonservice.enums.StatutBarbier;
import com.barberflow.salonservice.exceptions.RegleMetierException;
import com.barberflow.salonservice.exceptions.RessourceIntrouvableException;
import com.barberflow.salonservice.mappers.SalonMapper;
import com.barberflow.salonservice.repositories.BarbierRepository;
import com.barberflow.salonservice.repositories.PrestationRepository;
import com.barberflow.salonservice.repositories.SalonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Couche métier des barbiers. Règles appliquées :
 *  - un numéro de fauteuil est unique dans un salon ;
 *  - un barbier ne peut être associé qu'à des prestations de SON salon
 *    (règle impossible à garantir simplement en SQL, d'où la vérification ici).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ServiceBarbier implements IServiceBarbier {

    private final BarbierRepository barbierRepository;
    private final SalonRepository salonRepository;
    private final PrestationRepository prestationRepository;
    private final SalonMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<BarbierDTO> listerParSalon(Long salonId) {
        return barbierRepository.findBySalonIdAndActifTrue(salonId).stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BarbierDTO getBarbier(Long id) {
        return mapper.toDto(charger(id));
    }

    /** Barbiers actifs du salon sachant réaliser la prestation (utilisé par file-service). */
    @Override
    @Transactional(readOnly = true)
    public List<BarbierDTO> listerEligibles(Long salonId, Long prestationId) {
        return barbierRepository.findBySalonIdAndPrestations_IdAndActifTrue(salonId, prestationId)
                .stream().map(mapper::toDto).toList();
    }

    @Override
    public BarbierDTO creer(BarbierRequestDTO r) {
        Salon salon = chargerSalonActif(r.salonId());
        if (barbierRepository.existsBySalonIdAndNumeroFauteuil(r.salonId(), r.numeroFauteuil())) {
            throw new RegleMetierException("Le fauteuil " + r.numeroFauteuil() + " est déjà attribué dans ce salon");
        }
        Barbier b = new Barbier();
        b.setSalon(salon);
        appliquer(b, r);
        b.setStatut(StatutBarbier.DISPONIBLE);
        b.setActif(true);
        return mapper.toDto(barbierRepository.save(b));
    }

    @Override
    public BarbierDTO modifier(Long id, BarbierRequestDTO r) {
        Barbier b = charger(id);
        if (!b.getSalon().getId().equals(r.salonId())) {
            throw new RegleMetierException("Un barbier ne peut pas changer de salon");
        }
        boolean fauteuilChange = !Objects.equals(b.getNumeroFauteuil(), r.numeroFauteuil());
        if (fauteuilChange && barbierRepository.existsBySalonIdAndNumeroFauteuil(r.salonId(), r.numeroFauteuil())) {
            throw new RegleMetierException("Le fauteuil " + r.numeroFauteuil() + " est déjà attribué dans ce salon");
        }
        appliquer(b, r);
        return mapper.toDto(b);
    }

    @Override
    public BarbierDTO changerStatut(Long id, StatutBarbier statut) {
        Barbier b = charger(id);
        b.setStatut(statut);
        return mapper.toDto(b);
    }

    @Override
    public void desactiver(Long id) {
        charger(id).setActif(false);
    }

    private void appliquer(Barbier b, BarbierRequestDTO r) {
        b.setNom(r.nom());
        b.setPrenom(r.prenom());
        b.setNumeroFauteuil(r.numeroFauteuil());
        b.setPhotoUrl(r.photoUrl());
        b.setPrestations(chargerPrestationsDuSalon(r.salonId(), r.prestationIds()));
    }

    /** Charge les prestations demandées et vérifie qu'elles existent et appartiennent au salon. */
    private Set<Prestation> chargerPrestationsDuSalon(Long salonId, Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        List<Prestation> prestations = prestationRepository.findAllById(ids);
        if (prestations.size() != ids.size()) {
            throw new RessourceIntrouvableException("Une ou plusieurs prestations sont introuvables : " + ids);
        }
        for (Prestation p : prestations) {
            if (!p.getSalon().getId().equals(salonId)) {
                throw new RegleMetierException("La prestation '" + p.getNom() + "' n'appartient pas à ce salon");
            }
        }
        return new HashSet<>(prestations);
    }

    private Barbier charger(Long id) {
        return barbierRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Barbier introuvable : " + id));
    }

    private Salon chargerSalonActif(Long salonId) {
        Salon salon = salonRepository.findById(salonId)
                .orElseThrow(() -> new RessourceIntrouvableException("Salon introuvable : " + salonId));
        if (!salon.getActif()) {
            throw new RegleMetierException("Le salon " + salonId + " est désactivé");
        }
        return salon;
    }
}
