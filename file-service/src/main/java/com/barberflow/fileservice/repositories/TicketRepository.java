package com.barberflow.fileservice.repositories;

import com.barberflow.fileservice.entities.Ticket;
import com.barberflow.fileservice.enums.StatutTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByCodeSuivi(String codeSuivi);

    // Dernier numéro attribué aujourd'hui dans le salon (les numéros repartent de 1 chaque jour)
    @Query("SELECT COALESCE(MAX(t.numero), 0) FROM Ticket t " +
           "WHERE t.salonId = :salonId AND t.dateCreation >= :debutJournee")
    int dernierNumeroDuJour(@Param("salonId") Long salonId, @Param("debutJournee") LocalDateTime debutJournee);

    // File d'un barbier (ou ticket courant), du plus ancien au plus récent
    List<Ticket> findByBarbierIdAndStatutInOrderByDateCreationAscIdAsc(Long barbierId, Collection<StatutTicket> statuts);

    // Tickets « premier disponible » encore non attribués d'un salon
    List<Ticket> findBySalonIdAndBarbierIdIsNullAndStatutOrderByDateCreationAscIdAsc(Long salonId, StatutTicket statut);

    // Tickets d'un salon pour un ensemble de statuts (vue des barbiers, écran TV)
    List<Ticket> findBySalonIdAndStatutInOrderByDateCreationAscIdAsc(Long salonId, Collection<StatutTicket> statuts);

    /**
     * Prochain client pour un barbier : ses clients à lui, OU un client « premier disponible »
     * dont la prestation fait partie de ses compétences. Le plus ancien passe en premier.
     */
    @Query("SELECT t FROM Ticket t WHERE t.salonId = :salonId AND t.statut = :statut " +
           "AND (t.barbierId = :barbierId OR (t.barbierId IS NULL AND t.prestationId IN :prestationIds)) " +
           "ORDER BY t.dateCreation ASC, t.id ASC")
    List<Ticket> candidatsPourBarbier(@Param("salonId") Long salonId,
                                      @Param("barbierId") Long barbierId,
                                      @Param("prestationIds") Collection<Long> prestationIds,
                                      @Param("statut") StatutTicket statut);

    // Clients appelés qui ne se sont pas présentés depuis trop longtemps (tâche planifiée)
    List<Ticket> findByStatutAndDateAppelBefore(StatutTicket statut, LocalDateTime limite);
}
