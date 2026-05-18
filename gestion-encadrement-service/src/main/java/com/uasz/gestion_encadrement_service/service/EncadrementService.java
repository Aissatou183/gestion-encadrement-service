package com.uasz.gestion_encadrement_service.service;

import com.uasz.gestion_encadrement_service.client.SujetClient;
import com.uasz.gestion_encadrement_service.client.UtilisateurClient;
import com.uasz.gestion_encadrement_service.dto.*;
import com.uasz.gestion_encadrement_service.entity.*;
import com.uasz.gestion_encadrement_service.exception.BadRequestException;
import com.uasz.gestion_encadrement_service.repository.EncadrementRepository;
import com.uasz.gestion_encadrement_service.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EncadrementService {

    private final EncadrementRepository encadrementRepository;
    private final UtilisateurClient utilisateurClient;
    private final SujetClient sujetClient;
    private final JwtService jwtService;

    public EncadrementResponse creerEncadrementPrincipalAutomatique(Long sujetId, String token) {

        SujetResponse sujet = sujetClient.getSujet(sujetId, token);

        verifierSujetValideEtChoisi(sujet);

        if (encadrementRepository.existsBySujetIdAndTypeEncadreur(
                sujetId,
                TypeEncadreur.PRINCIPAL
        )) {
            throw new BadRequestException(
                    "Ce sujet possède déjà un encadreur principal."
            );
        }

        if (encadrementRepository.existsByEtudiantIdAndStatut(
                sujet.getEtudiantId(),
                StatutEncadrement.ACTIF
        )) {
            throw new BadRequestException(
                    "Cet étudiant possède déjà un projet actif."
            );
        }

        UtilisateurResponse enseignant =
                utilisateurClient.getUtilisateur(
                        sujet.getEnseignantId(),
                        token
                );

        verifierEnseignant(enseignant);
        verifierLimiteProjets(enseignant);

        Encadrement encadrement =
                construireEncadrement(
                        sujet,
                        enseignant,
                        TypeEncadreur.PRINCIPAL
                );

        return toResponse(
                encadrementRepository.save(encadrement)
        );
    }

    public EncadrementResponse ajouterEncadreurSecondaire(
            AffectationSecondaireRequest request,
            String token
    ) {

        SujetResponse sujet =
                sujetClient.getSujet(
                        request.getSujetId(),
                        token
                );

        verifierSujetValideEtChoisi(sujet);

        if (!encadrementRepository.existsBySujetIdAndTypeEncadreur(
                request.getSujetId(),
                TypeEncadreur.PRINCIPAL
        )) {
            throw new BadRequestException(
                    "Il faut d'abord créer l'encadreur principal."
            );
        }

        long nombreSecondaires =
                encadrementRepository.countBySujetIdAndTypeEncadreur(
                        request.getSujetId(),
                        TypeEncadreur.SECONDAIRE
                );

        if (nombreSecondaires >= 3) {
            throw new BadRequestException(
                    "Un projet ne peut pas avoir plus de 3 encadreurs secondaires."
            );
        }

        if (request.getEnseignantSecondaireId().equals(sujet.getEnseignantId())) {
            throw new BadRequestException(
                    "L'encadreur secondaire doit être différent de l'encadreur principal."
            );
        }

        if (encadrementRepository.existsBySujetIdAndEnseignantId(
                request.getSujetId(),
                request.getEnseignantSecondaireId()
        )) {
            throw new BadRequestException(
                    "Cet enseignant encadre déjà ce projet."
            );
        }

        UtilisateurResponse enseignant =
                utilisateurClient.getUtilisateur(
                        request.getEnseignantSecondaireId(),
                        token
                );

        verifierEnseignant(enseignant);
        verifierLimiteProjets(enseignant);

        Encadrement encadrement =
                construireEncadrement(
                        sujet,
                        enseignant,
                        TypeEncadreur.SECONDAIRE
                );

        return toResponse(
                encadrementRepository.save(encadrement)
        );
    }

    @Transactional(readOnly = true)
    public List<EncadrementResponse> listerTous() {
        return encadrementRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EncadrementResponse> listerActifs() {
        return encadrementRepository.findByStatut(StatutEncadrement.ACTIF)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EncadrementResponse> listerParSujet(Long sujetId) {
        return encadrementRepository.findBySujetId(sujetId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EncadrementResponse> listerParEnseignant(Long enseignantId) {
        return encadrementRepository.findByEnseignantId(enseignantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EncadrementResponse> listerParEtudiant(Long etudiantId) {
        return encadrementRepository.findByEtudiantId(etudiantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EncadrementResponse> mesEncadrements(String token) {

        Long userId = jwtService.extractUserId(token);
        String role = normaliserRole(jwtService.extractRole(token));

        if ("ENSEIGNANT".equals(role)) {
            return listerParEnseignant(userId);
        }

        if ("ETUDIANT".equals(role)) {
            return listerParEtudiant(userId);
        }

        return listerTous();
    }

    @Transactional(readOnly = true)
    public EncadrementResponse trouverParId(Long id) {
        return encadrementRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() ->
                        new BadRequestException("Encadrement introuvable.")
                );
    }

    public EncadrementResponse terminer(Long id) {

        Encadrement encadrement = get(id);

        if (encadrement.getStatut() == StatutEncadrement.TERMINE) {
            throw new BadRequestException(
                    "Cet encadrement est déjà terminé."
            );
        }

        encadrement.setStatut(StatutEncadrement.TERMINE);
        encadrement.setDateFin(LocalDateTime.now());

        return toResponse(encadrementRepository.save(encadrement));
    }

    public EncadrementResponse suspendre(Long id) {

        Encadrement encadrement = get(id);

        if (encadrement.getStatut() == StatutEncadrement.TERMINE) {
            throw new BadRequestException(
                    "Impossible de suspendre un encadrement terminé."
            );
        }

        if (encadrement.getStatut() == StatutEncadrement.SUSPENDU) {
            throw new BadRequestException(
                    "Cet encadrement est déjà suspendu."
            );
        }

        encadrement.setStatut(StatutEncadrement.SUSPENDU);

        return toResponse(encadrementRepository.save(encadrement));
    }

    public EncadrementResponse reprendre(Long id) {

        Encadrement encadrement = get(id);

        if (encadrement.getStatut() == StatutEncadrement.TERMINE) {
            throw new BadRequestException(
                    "Impossible de reprendre un encadrement terminé."
            );
        }

        if (encadrement.getStatut() != StatutEncadrement.SUSPENDU) {
            throw new BadRequestException(
                    "Seul un encadrement suspendu peut être repris."
            );
        }

        encadrement.setStatut(StatutEncadrement.ACTIF);
        encadrement.setDateFin(null);

        return toResponse(encadrementRepository.save(encadrement));
    }

    public void supprimer(Long id) {

        Encadrement encadrement = get(id);

        if (encadrement.getStatut() == StatutEncadrement.ACTIF) {
            throw new BadRequestException(
                    "Impossible de supprimer un encadrement actif."
            );
        }

        encadrementRepository.delete(encadrement);
    }

    private void verifierSujetValideEtChoisi(SujetResponse sujet) {

        if (sujet == null) {
            throw new BadRequestException("Sujet introuvable.");
        }

        if (sujet.getStatut() == null ||
                !"VALIDE".equalsIgnoreCase(sujet.getStatut().trim())) {
            throw new BadRequestException(
                    "Seul un sujet validé peut recevoir un encadrement."
            );
        }

        if (sujet.getEtudiantId() == null) {
            throw new BadRequestException(
                    "Le sujet doit être choisi par un étudiant."
            );
        }

        if (sujet.getEnseignantId() == null) {
            throw new BadRequestException(
                    "Le sujet doit avoir un enseignant proposant."
            );
        }
    }

    private void verifierEnseignant(UtilisateurResponse enseignant) {

        if (enseignant == null || enseignant.getRole() == null) {
            throw new BadRequestException("Utilisateur introuvable.");
        }

        String role = normaliserRole(enseignant.getRole());

        if (!"ENSEIGNANT".equals(role)) {
            throw new BadRequestException(
                    "L'utilisateur choisi n'est pas un enseignant."
            );
        }
    }

    private void verifierLimiteProjets(UtilisateurResponse enseignant) {

        Integer max = enseignant.getNombreMaxProjets();

        if (max == null || max <= 0) {
            max = Integer.MAX_VALUE;
        }

        long actifs =
                encadrementRepository.countByEnseignantIdAndStatut(
                        enseignant.getId(),
                        StatutEncadrement.ACTIF
                );

        if (actifs >= max) {
            throw new BadRequestException(
                    "Cet enseignant a atteint son nombre maximum de projets."
            );
        }
    }

    private Encadrement construireEncadrement(
            SujetResponse sujet,
            UtilisateurResponse enseignant,
            TypeEncadreur type
    ) {

        return Encadrement.builder()
                .sujetId(sujet.getId())
                .sujetTitre(sujet.getTitre())
                .etudiantId(sujet.getEtudiantId())
                .etudiantNomComplet(sujet.getEtudiantNomComplet())
                .etudiantNiveau(sujet.getNiveau())
                .enseignantId(enseignant.getId())
                .enseignantNomComplet(enseignant.nomComplet())
                .enseignantSpecialite(enseignant.getSpecialite())
                .typeEncadreur(type)
                .statut(StatutEncadrement.ACTIF)
                .dateAffectation(LocalDateTime.now())
                .build();
    }

    private Encadrement get(Long id) {
        return encadrementRepository.findById(id)
                .orElseThrow(() ->
                        new BadRequestException("Encadrement introuvable.")
                );
    }

    private String normaliserRole(String role) {
        if (role == null) {
            return "";
        }

        return role.replace("ROLE_", "")
                .trim()
                .toUpperCase();
    }

    private EncadrementResponse toResponse(Encadrement e) {

        return EncadrementResponse.builder()
                .id(e.getId())
                .sujetId(e.getSujetId())
                .sujetTitre(e.getSujetTitre())
                .etudiantId(e.getEtudiantId())
                .etudiantNomComplet(e.getEtudiantNomComplet())
                .etudiantNiveau(e.getEtudiantNiveau())
                .enseignantId(e.getEnseignantId())
                .enseignantNomComplet(e.getEnseignantNomComplet())
                .enseignantSpecialite(e.getEnseignantSpecialite())
                .typeEncadreur(e.getTypeEncadreur())
                .statut(e.getStatut())
                .dateAffectation(e.getDateAffectation())
                .dateFin(e.getDateFin())
                .build();
    }
}