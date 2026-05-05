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
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"sujetId", "enseignantId"})
})
public class Encadrement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private Long sujetId;

    @Column(nullable=false)
    private String sujetTitre;

    @Column(nullable=false)
    private Long etudiantId;

    @Column(nullable=false)
    private String etudiantNomComplet;

    @Column(nullable=false)
    private Long enseignantId;

    @Column(nullable=false)
    private String enseignantNomComplet;

    private String enseignantSpecialite;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=30)
    private TypeEncadreur typeEncadreur;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=30)
    private StatutEncadrement statut;

    private LocalDateTime dateAffectation;
    private LocalDateTime dateFin;
}
