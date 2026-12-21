package com.barberflow.salonservice.entities;

import jakarta.persistence.*;
import lombok.*;

/**
 * Un salon de coiffure. L'application est multi-salons :
 * chaque salon a ses propres barbiers, prestations et sa propre file.
 */
@Entity
@Table(name = "salon")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Salon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // AUTO_INCREMENT côté MySQL
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    private String adresse;

    @Column(nullable = false, length = 100)
    private String ville;

    @Column(length = 20)
    private String telephone;

    @Column(length = 500)
    private String description;

    // Suppression logique : on désactive un salon au lieu de le supprimer
    @Column(nullable = false)
    private Boolean actif = true;
}