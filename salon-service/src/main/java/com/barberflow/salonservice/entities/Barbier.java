package com.barberflow.salonservice.entities;

import com.barberflow.salonservice.enums.StatutBarbier;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashSet;
import java.util.Set;

/** Un barbier, rattaché à un salon et à un fauteuil numéroté. */
@Entity
@Table(name = "barbier")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Barbier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "salon_id", nullable = false)
    private Salon salon;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(name = "numero_fauteuil", nullable = false)
    private Integer numeroFauteuil;

    @Column(name = "photo_url")
    private String photoUrl;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private StatutBarbier statut = StatutBarbier.DISPONIBLE;

    @Column(nullable = false)
    private Boolean actif = true;

    // Compétences du barbier : relation plusieurs-à-plusieurs.
    // Barbier est le côté « propriétaire » : c'est lui qui décrit la table de jointure.
    // Set (et non List) : pas de doublon possible, et Hibernate le gère mieux.
    @ManyToMany
    @JoinTable(
            name = "barbier_prestation",
            joinColumns = @JoinColumn(name = "barbier_id"),
            inverseJoinColumns = @JoinColumn(name = "prestation_id")
    )
    private Set<Prestation> prestations = new HashSet<>();
}