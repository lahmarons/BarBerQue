package com.barberflow.authservice.entities;

import com.barberflow.authservice.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/** Entité de sécurité : un compte du personnel du salon. */
@Entity
@Table(name = "utilisateur")
@Getter @Setter
@NoArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    // sert d'identifiant de connexion
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // haché avec BCrypt : impossible de retrouver le mot de passe d'origine
    @Column(name = "mot_de_passe", nullable = false, length = 100)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(name = "salon_id")
    private Long salonId;

    @Column(name = "barbier_id")
    private Long barbierId;

    @Column(nullable = false)
    private Boolean actif = true;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;
}
