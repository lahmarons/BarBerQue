package com.barberflow.notificationservice.services;

import com.barberflow.notificationservice.dtos.NotificationDTO;
import com.barberflow.notificationservice.dtos.TicketEvenementDTO;
import com.barberflow.notificationservice.entities.Notification;
import com.barberflow.notificationservice.enums.CanalNotification;
import com.barberflow.notificationservice.enums.StatutEnvoi;
import com.barberflow.notificationservice.enums.TypeNotification;
import com.barberflow.notificationservice.exceptions.RessourceIntrouvableException;
import com.barberflow.notificationservice.repositories.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Traitement d'un événement reçu : rédiger le message, l'ENREGISTRER, puis l'ENVOYER par email
 * quand c'est possible. Un échec d'envoi n'empêche pas l'enregistrement : la notification
 * reste visible sur la page de suivi du client.
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ServiceNotification implements IServiceNotification {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    // false par défaut : en démo sans SMTP, les notifications sont seulement enregistrées
    @Value("${barberflow.mail.actif:false}")
    private boolean emailActif;

    @Override
    public void traiter(TicketEvenementDTO e) {
        TypeNotification type;
        try {
            type = TypeNotification.valueOf(e.type());
        } catch (IllegalArgumentException | NullPointerException ex) {
            log.warn("Type d'événement inconnu ignoré : {}", e.type());
            return;
        }

        Notification n = new Notification();
        n.setType(type);
        n.setTicketId(e.ticketId());
        n.setNumeroTicket(e.numero());
        n.setCodeSuivi(e.codeSuivi());
        n.setSalonId(e.salonId());
        n.setDestinataire(e.clientPrenom());
        n.setEmail(e.clientEmail());
        n.setTitre(titre(type, e));
        n.setMessage(message(type, e));
        n.setLue(false);
        n.setDateCreation(LocalDateTime.now());

        boolean aUneAdresse = e.clientEmail() != null && !e.clientEmail().isBlank();
        n.setCanal(aUneAdresse ? CanalNotification.EMAIL : CanalNotification.IN_APP);

        if (aUneAdresse && emailActif) {
            try {
                emailService.envoyer(e.clientEmail(), "BarberFlow - " + n.getTitre(), n.getMessage());
                n.setStatutEnvoi(StatutEnvoi.ENVOYEE);
            } catch (Exception ex) {
                // SMTP injoignable ou mal configuré : on garde la trace de l'erreur
                n.setStatutEnvoi(StatutEnvoi.ECHEC);
                n.setErreur(tronquer(ex.getMessage(), 255));
                log.error("Échec d'envoi de l'email pour le ticket #{} : {}", e.numero(), ex.getMessage());
            }
        } else {
            n.setStatutEnvoi(StatutEnvoi.NON_ENVOYEE);
        }

        notificationRepository.save(n);
        log.info("Notification {} enregistrée pour {} (ticket #{}, {})", type, e.clientPrenom(), e.numero(), n.getStatutEnvoi());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDTO> parCodeSuivi(String codeSuivi) {
        return notificationRepository.findByCodeSuiviOrderByDateCreationDesc(codeSuivi).stream().map(this::versDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDTO> parSalon(Long salonId) {
        return notificationRepository.findBySalonIdOrderByDateCreationDesc(salonId).stream().map(this::versDto).toList();
    }

    @Override
    public NotificationDTO marquerLue(Long id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Notification introuvable : " + id));
        n.setLue(true);
        return versDto(n);
    }

    // ---------------- Rédaction des messages ----------------

    private static String titre(TypeNotification type, TicketEvenementDTO e) {
        return switch (type) {
            case TICKET_CREE -> "Ticket #" + e.numero() + " confirmé";
            case CLIENT_APPELE -> "C'est votre tour !";
            case BIENTOT_VOTRE_TOUR -> "Vous êtes le prochain";
        };
    }

    private static String message(TypeNotification type, TicketEvenementDTO e) {
        String texte = switch (type) {
            case TICKET_CREE -> "Bonjour " + e.clientPrenom() + ", votre ticket #" + e.numero()
                    + " pour « " + e.prestationNom() + " » est enregistré. Position : " + e.position()
                    + (e.attenteEstimeeMinutes() != null ? ", attente estimée : environ " + e.attenteEstimeeMinutes() + " min" : "")
                    + ". Code de suivi : " + e.codeSuivi();
            case CLIENT_APPELE -> e.clientPrenom() + ", présentez-vous au fauteuil " + e.numeroFauteuil()
                    + (e.barbierPrenom() != null ? " (" + e.barbierPrenom() + ")" : "") + ". Ticket #" + e.numero() + ".";
            case BIENTOT_VOTRE_TOUR -> e.clientPrenom() + ", vous êtes le prochain"
                    + (e.barbierPrenom() != null ? " chez " + e.barbierPrenom() : "")
                    + (e.attenteEstimeeMinutes() != null ? " (environ " + e.attenteEstimeeMinutes() + " min)" : "")
                    + ". Restez à proximité du salon.";
        };
        return tronquer(texte, 500);
    }

    private static String tronquer(String texte, int max) {
        if (texte == null) {
            return null;
        }
        return texte.length() <= max ? texte : texte.substring(0, max);
    }

    private NotificationDTO versDto(Notification n) {
        return new NotificationDTO(n.getId(), n.getType(), n.getNumeroTicket(), n.getTitre(), n.getMessage(),
                n.getCanal(), n.getStatutEnvoi(), n.getLue(), n.getDateCreation());
    }
}
