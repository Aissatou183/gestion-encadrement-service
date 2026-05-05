package com.uasz.gestion_encadrement_service.service;

import com.uasz.gestion_encadrement_service.client.*;
import com.uasz.gestion_encadrement_service.dto.*;
import com.uasz.gestion_encadrement_service.entity.*;
import com.uasz.gestion_encadrement_service.exception.BadRequestException;
import com.uasz.gestion_encadrement_service.repository.*;
import com.uasz.gestion_encadrement_service.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class EncadrementService {

    private final EncadrementRepository encadrementRepository;
    private final SuiviEncadrementRepository suiviRepository;
    private final UtilisateurClient utilisateurClient;
    private final SujetClient sujetClient;
    private final JwtService jwtService;

    /*
     * RÈGLE CORRIGÉE :
     * L'enseignant qui a proposé le sujet devient automatiquement encadreur PRINCIPAL.
     * L'admin ne choisit pas l'encadreur principal.
     */
    public EncadrementResponse creerEncadrementPrincipalAutomatique(Long sujetId, String token) {
        SujetResponse sujet = sujetClient.getSujet(sujetId, token);

        verifierSujetValideEtChoisi(sujet);

        if (encadrementRepository.existsBySujetIdAndTypeEncadreur(sujetId, TypeEncadreur.PRINCIPAL)) {
            throw new BadRequestException("Ce sujet possède déjà un encadreur principal");
        }

        Long enseignantPrincipalId = sujet.getEnseignantId();

        UtilisateurResponse enseignant = utilisateurClient.getUtilisateur(enseignantPrincipalId, token);
        verifierEnseignant(enseignant);

        verifierLimiteProjets(enseignant);

        Encadrement encadrement = construireEncadrement(sujet, enseignant, TypeEncadreur.PRINCIPAL);

        return toResponse(encadrementRepository.save(encadrement));
    }

    /*
     * L'admin peut ajouter un encadreur secondaire.
     * Le secondaire doit être différent de l'enseignant principal/proposant.
     */
    public EncadrementResponse ajouterEncadreurSecondaire(AffectationSecondaireRequest request, String token) {
        SujetResponse sujet = sujetClient.getSujet(request.getSujetId(), token);

        verifierSujetValideEtChoisi(sujet);

        if (!encadrementRepository.existsBySujetIdAndTypeEncadreur(request.getSujetId(), TypeEncadreur.PRINCIPAL)) {
            throw new BadRequestException("Il faut d'abord créer l'encadreur principal automatique");
        }

        if (request.getEnseignantSecondaireId().equals(sujet.getEnseignantId())) {
            throw new BadRequestException("L'encadreur secondaire doit être différent de l'encadreur principal");
        }

        if (encadrementRepository.existsBySujetIdAndEnseignantId(request.getSujetId(), request.getEnseignantSecondaireId())) {
            throw new BadRequestException("Cet enseignant encadre déjà ce sujet");
        }

        UtilisateurResponse enseignant = utilisateurClient.getUtilisateur(request.getEnseignantSecondaireId(), token);
        verifierEnseignant(enseignant);
        verifierLimiteProjets(enseignant);

        Encadrement encadrement = construireEncadrement(sujet, enseignant, TypeEncadreur.SECONDAIRE);

        return toResponse(encadrementRepository.save(encadrement));
    }

    private void verifierSujetValideEtChoisi(SujetResponse sujet) {
        if (sujet == null) {
            throw new BadRequestException("Sujet introuvable");
        }

        if (!"VALIDE".equals(sujet.getStatut())) {
            throw new BadRequestException("Seul un sujet validé peut recevoir un encadrement");
        }

        if (sujet.getEtudiantId() == null) {
            throw new BadRequestException("Le sujet doit être choisi par un étudiant");
        }

        if (sujet.getEnseignantId() == null) {
            throw new BadRequestException("Le sujet doit avoir un enseignant proposant");
        }
    }

    private void verifierEnseignant(UtilisateurResponse enseignant) {
        if (enseignant == null || !"ENSEIGNANT".equals(enseignant.getRole())) {
            throw new BadRequestException("L'utilisateur choisi n'est pas un enseignant");
        }
    }

    private void verifierLimiteProjets(UtilisateurResponse enseignant) {
        Integer max = enseignant.getNombreMaxProjets() == null ? 1 : enseignant.getNombreMaxProjets();
        long actifs = encadrementRepository.countByEnseignantIdAndStatut(enseignant.getId(), StatutEncadrement.ACTIF);

        if (actifs >= max) {
            throw new BadRequestException("Cet enseignant a atteint son nombre maximum de projets");
        }
    }

    private Encadrement construireEncadrement(SujetResponse sujet, UtilisateurResponse enseignant, TypeEncadreur type) {
        return Encadrement.builder()
                .sujetId(sujet.getId())
                .sujetTitre(sujet.getTitre())
                .etudiantId(sujet.getEtudiantId())
                .etudiantNomComplet(sujet.getEtudiantNomComplet())
                .enseignantId(enseignant.getId())
                .enseignantNomComplet(enseignant.nomComplet())
                .enseignantSpecialite(enseignant.getSpecialite())
                .typeEncadreur(type)
                .statut(StatutEncadrement.ACTIF)
                .dateAffectation(LocalDateTime.now())
                .build();
    }

    public SuiviResponse ajouterSuivi(Long encadrementId, SuiviRequest request, String token) {
        Long enseignantId = jwtService.extractUserId(token);

        Encadrement encadrement = encadrementRepository.findById(encadrementId)
                .orElseThrow(() -> new BadRequestException("Encadrement introuvable"));

        if (!encadrement.getEnseignantId().equals(enseignantId)) {
            throw new BadRequestException("Vous ne pouvez ajouter un suivi que sur vos propres encadrements");
        }

        if (encadrement.getStatut() != StatutEncadrement.ACTIF) {
            throw new BadRequestException("Impossible d'ajouter un suivi à un encadrement non actif");
        }

        SuiviEncadrement suivi = SuiviEncadrement.builder()
                .encadrementId(encadrementId)
                .enseignantId(enseignantId)
                .enseignantNomComplet(jwtService.extractNomComplet(token))
                .titre(request.getTitre())
                .commentaire(request.getCommentaire())
                .avancementPourcentage(request.getAvancementPourcentage())
                .dateSuivi(LocalDateTime.now())
                .build();

        return toSuiviResponse(suiviRepository.save(suivi));
    }

    public List<EncadrementResponse> listerTous() {
        return encadrementRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<EncadrementResponse> listerActifs() {
        return encadrementRepository.findByStatut(StatutEncadrement.ACTIF).stream().map(this::toResponse).toList();
    }

    public List<EncadrementResponse> listerParSujet(Long sujetId) {
        return encadrementRepository.findBySujetId(sujetId).stream().map(this::toResponse).toList();
    }

    public List<EncadrementResponse> listerParEnseignant(Long enseignantId) {
        return encadrementRepository.findByEnseignantId(enseignantId).stream().map(this::toResponse).toList();
    }

    public List<EncadrementResponse> listerParEtudiant(Long etudiantId) {
        return encadrementRepository.findByEtudiantId(etudiantId).stream().map(this::toResponse).toList();
    }

    public List<EncadrementResponse> mesEncadrements(String token) {
        Long userId = jwtService.extractUserId(token);
        String role = jwtService.extractRole(token);

        if ("ENSEIGNANT".equals(role)) {
            return listerParEnseignant(userId);
        }

        if ("ETUDIANT".equals(role)) {
            return listerParEtudiant(userId);
        }

        return listerTous();
    }

    public EncadrementResponse trouverParId(Long id) {
        return encadrementRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new BadRequestException("Encadrement introuvable"));
    }

    public List<SuiviResponse> listerSuivis(Long encadrementId) {
        if (!encadrementRepository.existsById(encadrementId)) {
            throw new BadRequestException("Encadrement introuvable");
        }

        return suiviRepository.findByEncadrementIdOrderByDateSuiviDesc(encadrementId)
                .stream()
                .map(this::toSuiviResponse)
                .toList();
    }

    public EncadrementResponse terminer(Long id) {
        Encadrement encadrement = encadrementRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Encadrement introuvable"));

        encadrement.setStatut(StatutEncadrement.TERMINE);
        encadrement.setDateFin(LocalDateTime.now());

        return toResponse(encadrementRepository.save(encadrement));
    }

    public EncadrementResponse suspendre(Long id) {
        Encadrement encadrement = encadrementRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Encadrement introuvable"));

        encadrement.setStatut(StatutEncadrement.SUSPENDU);

        return toResponse(encadrementRepository.save(encadrement));
    }

    public void supprimer(Long id) {
        if (!encadrementRepository.existsById(id)) {
            throw new BadRequestException("Encadrement introuvable");
        }
        encadrementRepository.deleteById(id);
    }

    private EncadrementResponse toResponse(Encadrement e) {
        return EncadrementResponse.builder()
                .id(e.getId())
                .sujetId(e.getSujetId())
                .sujetTitre(e.getSujetTitre())
                .etudiantId(e.getEtudiantId())
                .etudiantNomComplet(e.getEtudiantNomComplet())
                .enseignantId(e.getEnseignantId())
                .enseignantNomComplet(e.getEnseignantNomComplet())
                .enseignantSpecialite(e.getEnseignantSpecialite())
                .typeEncadreur(e.getTypeEncadreur())
                .statut(e.getStatut())
                .dateAffectation(e.getDateAffectation())
                .dateFin(e.getDateFin())
                .build();
    }

    private SuiviResponse toSuiviResponse(SuiviEncadrement s) {
        return SuiviResponse.builder()
                .id(s.getId())
                .encadrementId(s.getEncadrementId())
                .enseignantId(s.getEnseignantId())
                .enseignantNomComplet(s.getEnseignantNomComplet())
                .titre(s.getTitre())
                .commentaire(s.getCommentaire())
                .avancementPourcentage(s.getAvancementPourcentage())
                .dateSuivi(s.getDateSuivi())
                .build();
    }
    public EncadrementResponse reprendre(Long id) {
        Encadrement encadrement = encadrementRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Encadrement introuvable"));

        if (encadrement.getStatut() != StatutEncadrement.SUSPENDU) {
            throw new BadRequestException("Seul un encadrement suspendu peut être repris");
        }

        encadrement.setStatut(StatutEncadrement.ACTIF);
        encadrement.setDateFin(null);

        return toResponse(encadrementRepository.save(encadrement));
    }
}
