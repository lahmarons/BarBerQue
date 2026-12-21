package com.barberflow.fileservice.services;

import com.barberflow.fileservice.clients.BarbierClientDTO;
import com.barberflow.fileservice.clients.PrestationClientDTO;
import com.barberflow.fileservice.clients.SalonRestClient;
import com.barberflow.fileservice.clients.StatutBarbierRequest;
import com.barberflow.fileservice.dtos.*;
import com.barberflow.fileservice.entities.Ticket;
import com.barberflow.fileservice.enums.StatutTicket;
import com.barberflow.fileservice.events.TicketEvenement;
import com.barberflow.fileservice.events.TypeEvenement;
import com.barberflow.fileservice.exceptions.RegleMetierException;
import com.barberflow.fileservice.exceptions.RessourceIntrouvableException;
import com.barberflow.fileservice.exceptions.ServiceIndisponibleException;
import com.barberflow.fileservice.repositories.TicketRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Supplier;

import static com.barberflow.fileservice.enums.StatutTicket.*;

/**
 * Cœur métier de BarberFlow : la file d'attente.
 *
 * Deux files coexistent dans un salon :
 *  - la file de chaque barbier (le client a choisi son barbier) ;
 *  - la file commune « premier disponible » (barbierId = null).
 * Un client « premier disponible » n'est attribué qu'au moment où un barbier compétent
 * clique sur « Suivant » (affectation tardive) : c'est plus juste qu'une affectation
 * immédiate, car on ne sait pas à l'avance quel barbier finira le premier.
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ServiceTicket implements IServiceTicket {

    // Un barbier « occupé » a un ticket dans l'un de ces statuts
    private static final List<StatutTicket> STATUTS_EN_SERVICE = List.of(APPELE, EN_COURS);

    private final TicketRepository ticketRepository;
    private final SalonRestClient salonClient;          // appels synchrones (OpenFeign)
    private final ApplicationEventPublisher evenements; // relayés vers RabbitMQ après commit

    // =====================================================================
    //  Côté client
    // =====================================================================

    @Override
    public TicketResponseDTO prendreTicket(TicketRequestDTO r) {
        // 1) Vérification d'existence de la prestation (appel synchrone à salon-service)
        PrestationClientDTO prestation = appelerSalon(() -> salonClient.getPrestation(r.prestationId()),
                "Prestation introuvable : " + r.prestationId());
        if (!r.salonId().equals(prestation.salonId()) || !Boolean.TRUE.equals(prestation.actif())) {
            throw new RegleMetierException("Cette prestation n'est pas proposée par ce salon");
        }

        // 2) Vérification du barbier choisi, ou qu'au moins un barbier peut servir le client
        if (r.barbierId() != null) {
            BarbierClientDTO barbier = appelerSalon(() -> salonClient.getBarbier(r.barbierId()),
                    "Barbier introuvable : " + r.barbierId());
            verifierBarbierChoisi(barbier, r.salonId(), prestation);
        } else if (barbiersDisponibles(r.salonId(), r.prestationId()).isEmpty()) {
            throw new RegleMetierException("Aucun barbier disponible ne réalise « " + prestation.nom() + " » pour le moment");
        }

        // 3) Création du ticket ; prix et durée sont copiés : l'historique reste juste
        //    même si le salon change ses tarifs plus tard
        Ticket t = new Ticket();
        t.setSalonId(r.salonId());
        t.setBarbierId(r.barbierId());
        t.setPremierDisponible(r.barbierId() == null);
        t.setPrestationId(prestation.id());
        t.setPrestationNom(prestation.nom());
        t.setPrix(prestation.prix());
        t.setDureeEstimeeMinutes(prestation.dureeMinutes());
        t.setClientPrenom(r.clientPrenom());
        t.setClientTelephone(r.clientTelephone());
        t.setClientEmail(r.clientEmail());
        t.setStatut(EN_ATTENTE);
        t.setPrevenu(false);
        t.setDateCreation(LocalDateTime.now());
        t.setCodeSuivi(UUID.randomUUID().toString());
        t.setNumero(ticketRepository.dernierNumeroDuJour(r.salonId(), LocalDate.now().atStartOfDay()) + 1);
        ticketRepository.save(t);

        TicketResponseDTO dto = versDto(t);
        // 4) Événement asynchrone : notification-service enverra la confirmation
        publier(TypeEvenement.TICKET_CREE, t, null, dto.position(), dto.attenteEstimeeMinutes());
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public TicketResponseDTO suivreTicket(String codeSuivi) {
        return versDto(chargerParCode(codeSuivi));
    }

    @Override
    public TicketResponseDTO annulerTicket(String codeSuivi) {
        Ticket t = chargerParCode(codeSuivi);
        exigerStatut(t, EN_ATTENTE, "Seul un ticket en attente peut être annulé");
        t.setStatut(ANNULE);
        t.setDateFin(LocalDateTime.now());
        return versDto(t);
    }

    /** État complet du salon pour la borne et l'écran TV. */
    @Override
    @Transactional(readOnly = true)
    public EtatSalonDTO etatSalon(Long salonId) {
        // Référencement pendant l'affichage : l'équipe vient de salon-service
        List<BarbierClientDTO> barbiers = appelerSalon(() -> salonClient.getBarbiersDuSalon(salonId),
                "Salon introuvable : " + salonId);
        Map<Long, BarbierClientDTO> parId = new HashMap<>();
        List<EtatBarbierDTO> cartes = new ArrayList<>();
        for (BarbierClientDTO b : barbiers) {
            parId.put(b.id(), b);
            List<Ticket> enService = ticketRepository.findByBarbierIdAndStatutInOrderByDateCreationAscIdAsc(b.id(), STATUTS_EN_SERVICE);
            List<Ticket> enAttente = ticketRepository.findByBarbierIdAndStatutInOrderByDateCreationAscIdAsc(b.id(), List.of(EN_ATTENTE));
            Integer numeroCourant = enService.isEmpty() ? null : enService.get(0).getNumero();
            cartes.add(new EtatBarbierDTO(b.id(), b.prenom(), b.numeroFauteuil(), b.statut(),
                    numeroCourant, enAttente.size(), chargeBarbier(b.id())));
        }
        int fileCommune = ticketRepository.findBySalonIdAndBarbierIdIsNullAndStatutOrderByDateCreationAscIdAsc(salonId, EN_ATTENTE).size();
        List<AppelDTO> appels = ticketRepository.findBySalonIdAndStatutInOrderByDateCreationAscIdAsc(salonId, List.of(APPELE))
                .stream()
                .map(t -> {
                    BarbierClientDTO b = parId.get(t.getBarbierId());
                    return new AppelDTO(t.getNumero(), t.getClientPrenom(),
                            b != null ? b.numeroFauteuil() : null, b != null ? b.prenom() : null);
                })
                .toList();
        return new EtatSalonDTO(salonId, cartes, fileCommune, appels);
    }

    // =====================================================================
    //  Côté barbier
    // =====================================================================

    /** Le barbier clique sur « Suivant » : on lui attribue le prochain client. */
    @Override
    public TicketResponseDTO appelerSuivant(Long barbierId) {
        BarbierClientDTO barbier = appelerSalon(() -> salonClient.getBarbier(barbierId),
                "Barbier introuvable : " + barbierId);
        if (!Boolean.TRUE.equals(barbier.actif())) {
            throw new RegleMetierException("Ce barbier est désactivé");
        }
        // Un barbier ne sert qu'un client à la fois
        List<Ticket> enService = ticketRepository.findByBarbierIdAndStatutInOrderByDateCreationAscIdAsc(barbierId, STATUTS_EN_SERVICE);
        if (!enService.isEmpty()) {
            throw new RegleMetierException("Terminez d'abord le ticket #" + enService.get(0).getNumero()
                    + " (ou marquez le client absent)");
        }

        // Ses clients + les clients « premier disponible » qu'il sait servir, du plus ancien au plus récent
        List<Ticket> candidats = ticketRepository.candidatsPourBarbier(barbier.salonId(), barbierId,
                competences(barbier), EN_ATTENTE);
        if (candidats.isEmpty()) {
            throw new RessourceIntrouvableException("Aucun client en attente pour " + barbier.prenom());
        }

        Ticket t = candidats.get(0);
        t.setBarbierId(barbierId); // affectation tardive pour un client « premier disponible »
        t.setStatut(APPELE);
        t.setDateAppel(LocalDateTime.now());
        // flush immédiat : si un autre barbier a pris ce client entre-temps, @Version
        // déclenche une erreur ici (traduite en HTTP 409 par GlobalExceptionHandler)
        ticketRepository.saveAndFlush(t);

        changerStatutBarbier(barbierId, "OCCUPE");
        publier(TypeEvenement.CLIENT_APPELE, t, barbier, 0, 0);
        prevenirProchainClient(barbier);
        return versDto(t);
    }

    /** Le client est installé dans le fauteuil. */
    @Override
    public TicketResponseDTO demarrer(Long ticketId) {
        Ticket t = charger(ticketId);
        exigerStatut(t, APPELE, "Seul un client appelé peut être installé");
        t.setStatut(EN_COURS);
        t.setDateDebut(LocalDateTime.now());
        return versDto(t);
    }

    @Override
    public TicketResponseDTO terminer(Long ticketId) {
        Ticket t = charger(ticketId);
        if (t.getStatut() != EN_COURS && t.getStatut() != APPELE) {
            throw new RegleMetierException("Le ticket #" + t.getNumero() + " n'est pas en cours (" + t.getStatut() + ")");
        }
        t.setStatut(TERMINE);
        t.setDateFin(LocalDateTime.now());
        libererBarbierSiInactif(t.getBarbierId());
        return versDto(t);
    }

    @Override
    public TicketResponseDTO marquerAbsent(Long ticketId) {
        Ticket t = charger(ticketId);
        exigerStatut(t, APPELE, "Seul un client appelé peut être marqué absent");
        t.setStatut(ABSENT);
        t.setDateFin(LocalDateTime.now());
        libererBarbierSiInactif(t.getBarbierId());
        return versDto(t);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketResponseDTO> listerParSalon(Long salonId, StatutTicket statut) {
        List<StatutTicket> statuts = statut != null ? List.of(statut) : List.of(EN_ATTENTE, APPELE, EN_COURS);
        return ticketRepository.findBySalonIdAndStatutInOrderByDateCreationAscIdAsc(salonId, statuts)
                .stream().map(this::versDto).toList();
    }

    /** Appelé par la tâche planifiée : un client appelé qui ne vient pas est marqué absent. */
    @Override
    public int marquerAbsentsAutomatiquement(int delaiMinutes) {
        LocalDateTime limite = LocalDateTime.now().minusMinutes(delaiMinutes);
        List<Ticket> oublies = ticketRepository.findByStatutAndDateAppelBefore(APPELE, limite);
        for (Ticket t : oublies) {
            t.setStatut(ABSENT);
            t.setDateFin(LocalDateTime.now());
            log.info("Ticket #{} marqué ABSENT (appelé depuis plus de {} min)", t.getNumero(), delaiMinutes);
        }
        ticketRepository.flush();
        oublies.stream().map(Ticket::getBarbierId).distinct().forEach(this::libererBarbierSiInactif);
        return oublies.size();
    }

    // =====================================================================
    //  Estimation du temps d'attente
    // =====================================================================

    /** Conversion entité -> DTO, avec calcul de la position et de l'attente. */
    private TicketResponseDTO versDto(Ticket t) {
        Integer position = null;
        Integer attente = null;
        if (t.getStatut() == EN_ATTENTE) {
            int[] estimation = t.getBarbierId() != null ? estimerFileBarbier(t) : estimerFileCommune(t);
            position = estimation[0];
            attente = estimation[1] >= 0 ? estimation[1] : null;
        } else if (t.getStatut() == APPELE) {
            position = 0;
            attente = 0;
        }
        return new TicketResponseDTO(t.getId(), t.getNumero(), t.getCodeSuivi(), t.getSalonId(), t.getBarbierId(),
                t.getPremierDisponible(), t.getPrestationId(), t.getPrestationNom(), t.getPrix(),
                t.getDureeEstimeeMinutes(), t.getClientPrenom(), t.getStatut(), position, attente,
                t.getDateCreation(), t.getDateAppel(), t.getDateDebut(), t.getDateFin());
    }

    /** Client d'un barbier précis : temps restant du client en cours + durées des clients devant. */
    private int[] estimerFileBarbier(Ticket t) {
        List<Ticket> file = ticketRepository.findByBarbierIdAndStatutInOrderByDateCreationAscIdAsc(t.getBarbierId(), List.of(EN_ATTENTE));
        int index = indexDe(file, t);
        int attente = resteClientEnCours(t.getBarbierId()) + sommeDurees(file.subList(0, index));
        return new int[]{index + 1, attente};
    }

    /**
     * Client « premier disponible » : on prend le barbier compétent le moins chargé,
     * et on répartit les clients communs placés devant entre les barbiers compétents.
     * C'est une estimation, volontairement simple.
     */
    private int[] estimerFileCommune(Ticket t) {
        List<Ticket> file = ticketRepository.findBySalonIdAndBarbierIdIsNullAndStatutOrderByDateCreationAscIdAsc(t.getSalonId(), EN_ATTENTE);
        int index = indexDe(file, t);
        try {
            List<BarbierClientDTO> eligibles = barbiersDisponibles(t.getSalonId(), t.getPrestationId());
            if (eligibles.isEmpty()) {
                return new int[]{index + 1, -1};
            }
            int chargeMin = eligibles.stream().mapToInt(b -> chargeBarbier(b.id())).min().orElse(0);
            int attente = chargeMin + sommeDurees(file.subList(0, index)) / eligibles.size();
            return new int[]{index + 1, attente};
        } catch (RuntimeException e) {
            // salon-service injoignable : on affiche la position sans estimation
            log.warn("Estimation impossible pour le ticket #{} : {}", t.getNumero(), e.getMessage());
            return new int[]{index + 1, -1};
        }
    }

    /** Charge totale d'un barbier en minutes : client en cours + clients qui l'attendent. */
    private int chargeBarbier(Long barbierId) {
        return resteClientEnCours(barbierId) + sommeDurees(
                ticketRepository.findByBarbierIdAndStatutInOrderByDateCreationAscIdAsc(barbierId, List.of(EN_ATTENTE)));
    }

    /** Minutes restantes pour le client en cours (au moins 1 si le barbier dépasse la durée prévue). */
    private int resteClientEnCours(Long barbierId) {
        int reste = 0;
        for (Ticket c : ticketRepository.findByBarbierIdAndStatutInOrderByDateCreationAscIdAsc(barbierId, STATUTS_EN_SERVICE)) {
            if (c.getStatut() == EN_COURS && c.getDateDebut() != null) {
                long ecoule = Duration.between(c.getDateDebut(), LocalDateTime.now()).toMinutes();
                reste += Math.max(1, c.getDureeEstimeeMinutes() - (int) ecoule);
            } else {
                reste += c.getDureeEstimeeMinutes();
            }
        }
        return reste;
    }

    private static int sommeDurees(List<Ticket> tickets) {
        return tickets.stream().mapToInt(Ticket::getDureeEstimeeMinutes).sum();
    }

    private static int indexDe(List<Ticket> file, Ticket t) {
        for (int i = 0; i < file.size(); i++) {
            if (file.get(i).getId().equals(t.getId())) {
                return i;
            }
        }
        return file.size();
    }

    // =====================================================================
    //  Outils internes
    // =====================================================================

    private void verifierBarbierChoisi(BarbierClientDTO b, Long salonId, PrestationClientDTO prestation) {
        if (!salonId.equals(b.salonId())) {
            throw new RegleMetierException("Ce barbier ne travaille pas dans ce salon");
        }
        if (!b.peutRecevoirDesClients()) {
            throw new RegleMetierException(b.prenom() + " ne prend pas de nouveaux clients pour le moment (" + b.statut() + ")");
        }
        if (b.prestationIds() == null || !b.prestationIds().contains(prestation.id())) {
            throw new RegleMetierException(b.prenom() + " ne réalise pas la prestation « " + prestation.nom() + " »");
        }
    }

    /** Barbiers compétents pour la prestation et en mesure de recevoir des clients. */
    private List<BarbierClientDTO> barbiersDisponibles(Long salonId, Long prestationId) {
        return appelerSalon(() -> salonClient.getBarbiersEligibles(salonId, prestationId),
                "Salon introuvable : " + salonId)
                .stream().filter(BarbierClientDTO::peutRecevoirDesClients).toList();
    }

    private static Collection<Long> competences(BarbierClientDTO b) {
        // Une clause IN vide est invalide en SQL : -1 ne correspond à aucune prestation
        return (b.prestationIds() == null || b.prestationIds().isEmpty()) ? List.of(-1L) : b.prestationIds();
    }

    /** Prévient (une seule fois) le client qui devient le prochain de ce barbier. */
    private void prevenirProchainClient(BarbierClientDTO barbier) {
        List<Ticket> file = ticketRepository.findByBarbierIdAndStatutInOrderByDateCreationAscIdAsc(barbier.id(), List.of(EN_ATTENTE));
        if (!file.isEmpty() && !Boolean.TRUE.equals(file.get(0).getPrevenu())) {
            Ticket prochain = file.get(0);
            prochain.setPrevenu(true);
            publier(TypeEvenement.BIENTOT_VOTRE_TOUR, prochain, barbier, 1, resteClientEnCours(barbier.id()));
        }
    }

    /** Remet le barbier DISPONIBLE s'il n'a plus de client appelé ou en cours. */
    private void libererBarbierSiInactif(Long barbierId) {
        if (barbierId != null
                && ticketRepository.findByBarbierIdAndStatutInOrderByDateCreationAscIdAsc(barbierId, STATUTS_EN_SERVICE).isEmpty()) {
            changerStatutBarbier(barbierId, "DISPONIBLE");
        }
    }

    /** Mise à jour du statut dans salon-service ; un échec ne doit pas bloquer la file. */
    private void changerStatutBarbier(Long barbierId, String statut) {
        try {
            salonClient.changerStatut(barbierId, new StatutBarbierRequest(statut));
        } catch (FeignException e) {
            log.warn("Statut du barbier {} non mis à jour ({}) : {}", barbierId, statut, e.getMessage());
        }
    }

    /**
     * Enveloppe des appels OpenFeign : traduit les erreurs HTTP de salon-service
     * en exceptions métier de file-service (404 -> 404, panne -> 503).
     */
    private <T> T appelerSalon(Supplier<T> appel, String messageSiIntrouvable) {
        try {
            return appel.get();
        } catch (FeignException.NotFound e) {
            throw new RessourceIntrouvableException(messageSiIntrouvable);
        } catch (FeignException e) {
            throw new ServiceIndisponibleException("salon-service est indisponible, réessayez dans un instant");
        }
    }

    private void publier(TypeEvenement type, Ticket t, BarbierClientDTO barbier, Integer position, Integer attente) {
        evenements.publishEvent(new TicketEvenement(type, t.getId(), t.getNumero(), t.getCodeSuivi(),
                t.getSalonId(), t.getBarbierId(),
                barbier != null ? barbier.prenom() : null,
                barbier != null ? barbier.numeroFauteuil() : null,
                t.getClientPrenom(), t.getClientEmail(), t.getClientTelephone(), t.getPrestationNom(),
                position, attente, LocalDateTime.now()));
    }

    private Ticket charger(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Ticket introuvable : " + id));
    }

    private Ticket chargerParCode(String code) {
        return ticketRepository.findByCodeSuivi(code)
                .orElseThrow(() -> new RessourceIntrouvableException("Ticket introuvable : " + code));
    }

    private static void exigerStatut(Ticket t, StatutTicket attendu, String message) {
        if (t.getStatut() != attendu) {
            throw new RegleMetierException(message + " (ticket #" + t.getNumero() + " : " + t.getStatut() + ")");
        }
    }
}
