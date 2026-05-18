package com.uasz.gestion_encadrement_service.controller;

import com.uasz.gestion_encadrement_service.dto.AffectationSecondaireRequest;
import com.uasz.gestion_encadrement_service.dto.EncadrementResponse;
import com.uasz.gestion_encadrement_service.exception.BadRequestException;
import com.uasz.gestion_encadrement_service.service.EncadrementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/encadrements")
@RequiredArgsConstructor
public class EncadrementController {

    private final EncadrementService encadrementService;

    /*
     * =========================================
     * EXTRACTION TOKEN JWT
     * =========================================
     */

    private String token(String authorizationHeader) {

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            throw new BadRequestException(
                    "Token JWT manquant ou invalide."
            );
        }

        return authorizationHeader.substring(7);
    }

    /*
     * =========================================
     * CREATION ENCADREUR PRINCIPAL
     * =========================================
     */

    @PostMapping("/auto-principal/{sujetId}")
    public EncadrementResponse creerPrincipalAutomatique(
            @PathVariable Long sujetId,
            @RequestHeader("Authorization") String authorizationHeader
    ) {

        return encadrementService
                .creerEncadrementPrincipalAutomatique(
                        sujetId,
                        token(authorizationHeader)
                );
    }

    /*
     * =========================================
     * AJOUT ENCADREUR SECONDAIRE
     * =========================================
     */

    @PostMapping("/secondaire")
    public EncadrementResponse ajouterSecondaire(
            @Valid @RequestBody AffectationSecondaireRequest request,
            @RequestHeader("Authorization") String authorizationHeader
    ) {

        return encadrementService
                .ajouterEncadreurSecondaire(
                        request,
                        token(authorizationHeader)
                );
    }

    /*
     * =========================================
     * LISTES
     * =========================================
     */

    @GetMapping
    public List<EncadrementResponse> listerTous() {
        return encadrementService.listerTous();
    }

    @GetMapping("/actifs")
    public List<EncadrementResponse> listerActifs() {
        return encadrementService.listerActifs();
    }

    @GetMapping("/mes-encadrements")
    public List<EncadrementResponse> mesEncadrements(
            @RequestHeader("Authorization") String authorizationHeader
    ) {

        return encadrementService.mesEncadrements(
                token(authorizationHeader)
        );
    }

    @GetMapping("/sujet/{sujetId}")
    public List<EncadrementResponse> listerParSujet(
            @PathVariable Long sujetId
    ) {

        return encadrementService.listerParSujet(sujetId);
    }

    @GetMapping("/enseignant/{enseignantId}")
    public List<EncadrementResponse> listerParEnseignant(
            @PathVariable Long enseignantId
    ) {

        return encadrementService.listerParEnseignant(enseignantId);
    }

    @GetMapping("/etudiant/{etudiantId}")
    public List<EncadrementResponse> listerParEtudiant(
            @PathVariable Long etudiantId
    ) {

        return encadrementService.listerParEtudiant(etudiantId);
    }

    /*
     * =========================================
     * TROUVER PAR ID
     * =========================================
     */

    @GetMapping("/{id}")
    public EncadrementResponse trouverParId(
            @PathVariable Long id
    ) {

        return encadrementService.trouverParId(id);
    }

    /*
     * =========================================
     * TERMINER
     * =========================================
     */

    @PutMapping("/{id}/terminer")
    public EncadrementResponse terminer(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorizationHeader
    ) {

        token(authorizationHeader);

        return encadrementService.terminer(id);
    }

    /*
     * =========================================
     * SUSPENDRE
     * =========================================
     */

    @PutMapping("/{id}/suspendre")
    public EncadrementResponse suspendre(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorizationHeader
    ) {

        token(authorizationHeader);

        return encadrementService.suspendre(id);
    }

    /*
     * =========================================
     * REPRENDRE
     * =========================================
     */

    @PutMapping("/{id}/reprendre")
    public EncadrementResponse reprendre(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorizationHeader
    ) {

        token(authorizationHeader);

        return encadrementService.reprendre(id);
    }

    /*
     * =========================================
     * SUPPRIMER
     * =========================================
     */

    @DeleteMapping("/{id}")
    public Map<String, String> supprimer(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorizationHeader
    ) {

        token(authorizationHeader);

        encadrementService.supprimer(id);

        return Map.of(
                "message",
                "Encadrement supprimé avec succès."
        );
    }
}