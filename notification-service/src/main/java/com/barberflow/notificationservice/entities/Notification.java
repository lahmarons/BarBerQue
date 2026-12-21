package com.barberflow.notificationservice.entities;

import com.barberflow.notificationservice.enums.CanalNotification;
import com.barberflow.notificationservice.enums.StatutEnvoi;
import com.barberflow.notificationservice.enums.TypeNotification;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/** Une notification créée à partir d'un message RabbitMQ. */
@Entity
@Table(name = "notification")
@Getter @Setter
@NoArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private TypeNotification type;

    @Column(name = "ticket_id", nullable = false)
    private Long ticketId;

    @Column(name = "numero_ticket", nullable = false)
    private Integer numeroTicket;

    @Column(name = "code_suivi", nullable = false, length = 36)
    private String codeSuivi;

    @Column(name = "salon_id", nullable = false)
    private Long salonId;

    @Column(nullable = false, length = 100)
    private String destinataire;

    @Column(length = 150)
    private String email;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(nullable = false, length = 500)
    private String message;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 10)
    private CanalNotification canal;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "statut_envoi", nullable = false, length = 15)
    private StatutEnvoi statutEnvoi;

    @Column(length = 255)
    private String erreur;

    @Column(nullable = false)
    private Boolean lue = false;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;
}
