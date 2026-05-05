package com.uasz.gestion_encadrement_service.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UtilisateurResponse {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String role;

    private String specialite;
    private Integer nombreMaxProjets;
    private String typeEnseignant;

    private String matricule;
    private String filiere;
    private String niveau;

    public String nomComplet() {
        return ((prenom == null ? "" : prenom) + " " + (nom == null ? "" : nom)).trim();
    }
}
