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
public class SuiviEncadrement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private Long encadrementId;

    @Column(nullable=false)
    private Long enseignantId;

    @Column(nullable=false)
    private String enseignantNomComplet;

    @Column(nullable=false)
    private String titre;

    @Column(nullable=false, columnDefinition = "TEXT")
    private String commentaire;

    private Integer avancementPourcentage;
    private LocalDateTime dateSuivi;
}
