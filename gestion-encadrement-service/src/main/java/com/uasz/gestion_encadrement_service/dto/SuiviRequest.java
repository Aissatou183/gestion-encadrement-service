package com.uasz.gestion_encadrement_service.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SuiviRequest {

    @NotBlank(message = "Le titre du suivi est obligatoire")
    private String titre;

    @NotBlank(message = "Le commentaire est obligatoire")
    private String commentaire;

    @NotNull(message = "Le pourcentage d'avancement est obligatoire")
    @Min(value = 0)
    @Max(value = 100)
    private Integer avancementPourcentage;
}
