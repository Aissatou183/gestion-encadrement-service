package com.uasz.gestion_encadrement_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AffectationSecondaireRequest {

    @NotNull(message = "L'identifiant du sujet est obligatoire")
    private Long sujetId;

    @NotNull(message = "L'identifiant de l'encadreur secondaire est obligatoire")
    private Long enseignantSecondaireId;
}
