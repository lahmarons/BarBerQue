package com.barberflow.salonservice.services;

import com.barberflow.salonservice.dtos.SalonDTO;
import com.barberflow.salonservice.dtos.SalonRequestDTO;
import com.barberflow.salonservice.entities.Salon;
import com.barberflow.salonservice.exceptions.RessourceIntrouvableException;
import com.barberflow.salonservice.mappers.SalonMapper;
import com.barberflow.salonservice.repositories.SalonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Couche métier des salons.
 * @Transactional : chaque méthode s'exécute dans une transaction ; la conversion en DTO
 * se fait à l'intérieur, ce qui permet de lire les relations LAZY (open-in-view est désactivé).
 */
@Service
@RequiredArgsConstructor // injection par constructeur des champs final (Lombok)
@Transactional
public class ServiceSalon implements IServiceSalon {

    private final SalonRepository salonRepository;
    private final SalonMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<SalonDTO> listerSalonsActifs() {
        return salonRepository.findByActifTrue().stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SalonDTO getSalon(Long id) {
        return mapper.toDto(charger(id));
    }

    @Override
    public SalonDTO creer(SalonRequestDTO r) {
        Salon salon = new Salon();
        appliquer(salon, r);
        salon.setActif(true);
        return mapper.toDto(salonRepository.save(salon));
    }

    @Override
    public SalonDTO modifier(Long id, SalonRequestDTO r) {
        Salon salon = charger(id);
        appliquer(salon, r);
        // Pas besoin d'appeler save() : l'entité est gérée par JPA, les changements
        // sont enregistrés automatiquement à la fin de la transaction (dirty checking)
        return mapper.toDto(salon);
    }

    @Override
    public void desactiver(Long id) {
        // Suppression logique : on garde l'historique (tickets, statistiques)
        charger(id).setActif(false);
    }

    private Salon charger(Long id) {
        return salonRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Salon introuvable : " + id));
    }

    private void appliquer(Salon salon, SalonRequestDTO r) {
        salon.setNom(r.nom());
        salon.setAdresse(r.adresse());
        salon.setVille(r.ville());
        salon.setTelephone(r.telephone());
        salon.setDescription(r.description());
    }
}
