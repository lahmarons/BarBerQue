package com.barberflow.salonservice.entities;

import com.barberflow.salonservice.enums.CategoriePrestation;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

/** Une prestation du catalogue d'un salon (prix et durée servent au calcul d'attente). */
@Entity
@Table(name = "prestation")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Prestation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Plusieurs prestations appartiennent à un salon.
    // LAZY : le salon n'est chargé depuis la base que si on y accède.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "salon_id", nullable = false)
    private Salon salon;

    @Column(nullable = false, length = 100)
    private String nom;

    // STRING : on stocke "COUPE" et non 0, 1, 2…
    // JdbcTypeCode : force VARCHAR, sinon Hibernate attend un type ENUM natif MySQL
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private CategoriePrestation categorie;

    // BigDecimal pour l'argent : aucune erreur d'arrondi (contrairement à double)
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal prix;

    @Column(name = "duree_minutes", nullable = false)
    private Integer dureeMinutes;

    @Column(nullable = false)
    private Boolean actif = true;
}