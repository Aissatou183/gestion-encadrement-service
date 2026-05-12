package com.uasz.gestion_encadrement_service.dto;

import com.uasz.gestion_encadrement_service.entity.StatutEncadrement;
import com.uasz.gestion_encadrement_service.entity.TypeEncadreur;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EncadrementResponse {

    private Long id;

    private Long sujetId;
    private String sujetTitre;

    private Long etudiantId;
    private String etudiantNomComplet;
    private String etudiantNiveau;

    private Long enseignantId;
    private String enseignantNomComplet;
    private String enseignantSpecialite;

    private TypeEncadreur typeEncadreur;
    private StatutEncadrement statut;

    private LocalDateTime dateAffectation;
    private LocalDateTime dateFin;
}