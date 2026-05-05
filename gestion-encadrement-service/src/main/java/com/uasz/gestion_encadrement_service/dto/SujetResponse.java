package com.uasz.gestion_encadrement_service.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SujetResponse {
    private Long id;
    private String titre;
    private String description;
    private String domaine;
    private String niveau;

    private Long enseignantId;
    private String enseignantNomComplet;

    private Long etudiantId;
    private String etudiantNomComplet;

    private String statut;
}
