package com.barberflow.fileservice.entities;

import com.barberflow.fileservice.enums.StatutTicket;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Un ticket de file d'attente.
 * salonId / barbierId / prestationId sont de simples identifiants : ces données
 * appartiennent à salon-service (une base par microservice, pas de jointure SQL).
 */
@Entity
@Table(name = "ticket")
@Getter @Setter
@NoArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer numero;

    @Column(name = "code_suivi", nullable = false, unique = true, length = 36)
    private String codeSuivi;

    @Column(name = "salon_id", nullable = false)
    private Long salonId;

    // null = client « premier disponible » pas encore pris en charge
    @Column(name = "barbier_id")
    private Long barbierId;

    @Column(name = "premier_disponible", nullable = false)
    private Boolean premierDisponible;

    @Column(name = "prestation_id", nullable = false)
    private Long prestationId;

    @Column(name = "prestation_nom", nullable = false, length = 100)
    private String prestationNom;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal prix;

    @Column(name = "duree_estimee_minutes", nullable = false)
    private Integer dureeEstimeeMinutes;

    @Column(name = "client_prenom", nullable = false, length = 100)
    private String clientPrenom;

    @Column(name = "client_telephone", length = 20)
    private String clientTelephone;

    @Column(name = "client_email", length = 150)
    private String clientEmail;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private StatutTicket statut;

    @Column(nullable = false)
    private Boolean prevenu = false;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_appel")
    private LocalDateTime dateAppel;

    @Column(name = "date_debut")
    private LocalDateTime dateDebut;

    @Column(name = "date_fin")
    private LocalDateTime dateFin;

    // Verrouillage optimiste : si deux barbiers modifient le même ticket en même temps,
    // le second reçoit une erreur au lieu d'écraser silencieusement le premier.
    @Version
    @Column(nullable = false)
    private Long version;
}
