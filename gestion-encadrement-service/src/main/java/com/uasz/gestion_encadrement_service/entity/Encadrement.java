package com.uasz.gestion_encadrement_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "encadrements",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_sujet_enseignant",
                        columnNames = {"sujetId", "enseignantId"}
                )
        },
        indexes = {
                @Index(name = "idx_encadrement_sujet", columnList = "sujetId"),
                @Index(name = "idx_encadrement_etudiant", columnList = "etudiantId"),
                @Index(name = "idx_encadrement_enseignant", columnList = "enseignantId"),
                @Index(name = "idx_encadrement_statut", columnList = "statut"),
                @Index(name = "idx_encadrement_type", columnList = "typeEncadreur")
        }
)
public class Encadrement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long sujetId;

    @Column(nullable = false, length = 255)
    private String sujetTitre;

    @Column(nullable = false)
    private Long etudiantId;

    @Column(nullable = false, length = 180)
    private String etudiantNomComplet;

    @Column(nullable = false, length = 30)
    private String etudiantNiveau;

    @Column(nullable = false)
    private Long enseignantId;

    @Column(nullable = false, length = 180)
    private String enseignantNomComplet;

    @Column(length = 120)
    private String enseignantSpecialite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeEncadreur typeEncadreur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutEncadrement statut;

    @Column(nullable = false)
    private LocalDateTime dateAffectation;

    private LocalDateTime dateFin;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    @Column(nullable = false)
    private LocalDateTime dateModification;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();

        if (dateCreation == null) dateCreation = now;
        if (dateModification == null) dateModification = now;
        if (dateAffectation == null) dateAffectation = now;
        if (statut == null) statut = StatutEncadrement.ACTIF;
    }

    @PreUpdate
    public void preUpdate() {
        dateModification = LocalDateTime.now();
    }

    public boolean estPrincipal() {
        return TypeEncadreur.PRINCIPAL.equals(typeEncadreur);
    }

    public boolean estSecondaire() {
        return TypeEncadreur.SECONDAIRE.equals(typeEncadreur);
    }

    public boolean estActif() {
        return StatutEncadrement.ACTIF.equals(statut);
    }

    public boolean estSuspendu() {
        return StatutEncadrement.SUSPENDU.equals(statut);
    }

    public boolean estTermine() {
        return StatutEncadrement.TERMINE.equals(statut);
    }
}