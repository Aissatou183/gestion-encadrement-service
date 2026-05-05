package com.uasz.gestion_encadrement_service.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SuiviResponse {
    private Long id;
    private Long encadrementId;
    private Long enseignantId;
    private String enseignantNomComplet;
    private String titre;
    private String commentaire;
    private Integer avancementPourcentage;
    private LocalDateTime dateSuivi;
}
