package com.uasz.gestion_encadrement_service.controller;

import com.uasz.gestion_encadrement_service.dto.*;
import com.uasz.gestion_encadrement_service.service.EncadrementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/encadrements")
@RequiredArgsConstructor
public class EncadrementController {

    private final EncadrementService encadrementService;

    private String token(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return "";
        }
        return authorizationHeader.substring(7);
    }

    @PostMapping("/auto-principal/{sujetId}")
    public EncadrementResponse creerPrincipalAutomatique(
            @PathVariable Long sujetId,
            @RequestHeader("Authorization") String authorizationHeader
    ) {
        return encadrementService.creerEncadrementPrincipalAutomatique(
                sujetId,
                token(authorizationHeader)
        );
    }

    @PostMapping("/secondaire")
    public EncadrementResponse ajouterSecondaire(
            @Valid @RequestBody AffectationSecondaireRequest request,
            @RequestHeader("Authorization") String authorizationHeader
    ) {
        return encadrementService.ajouterEncadreurSecondaire(
                request,
                token(authorizationHeader)
        );
    }

    // ✅ AJOUTER UN SUIVI : titre + commentaire + avancement
    @PostMapping("/{id}/suivis")
    public SuiviResponse ajouterSuivi(
            @PathVariable Long id,
            @Valid @RequestBody SuiviRequest request,
            @RequestHeader("Authorization") String authorizationHeader
    ) {
        return encadrementService.ajouterSuivi(
                id,
                request,
                token(authorizationHeader)
        );
    }

    // ✅ LISTER LES SUIVIS D’UN ENCADREMENT
    @GetMapping("/{id}/suivis")
    public List<SuiviResponse> listerSuivis(@PathVariable Long id) {
        return encadrementService.listerSuivis(id);
    }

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
        return encadrementService.mesEncadrements(token(authorizationHeader));
    }

    @GetMapping("/sujet/{sujetId}")
    public List<EncadrementResponse> listerParSujet(@PathVariable Long sujetId) {
        return encadrementService.listerParSujet(sujetId);
    }

    @GetMapping("/enseignant/{enseignantId}")
    public List<EncadrementResponse> listerParEnseignant(@PathVariable Long enseignantId) {
        return encadrementService.listerParEnseignant(enseignantId);
    }

    @GetMapping("/etudiant/{etudiantId}")
    public List<EncadrementResponse> listerParEtudiant(@PathVariable Long etudiantId) {
        return encadrementService.listerParEtudiant(etudiantId);
    }

    @GetMapping("/{id}")
    public EncadrementResponse trouverParId(@PathVariable Long id) {
        return encadrementService.trouverParId(id);
    }

    @PutMapping("/{id}/terminer")
    public EncadrementResponse terminer(@PathVariable Long id) {
        return encadrementService.terminer(id);
    }

    @PutMapping("/{id}/suspendre")
    public EncadrementResponse suspendre(@PathVariable Long id) {
        return encadrementService.suspendre(id);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> supprimer(@PathVariable Long id) {
        encadrementService.supprimer(id);
        return Map.of("message", "Encadrement supprimé avec succès");
    }

    @PutMapping("/{id}/reprendre")
    public EncadrementResponse reprendre(@PathVariable Long id) {
        return encadrementService.reprendre(id);
    }
}