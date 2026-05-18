package com.uasz.gestion_encadrement_service.repository;

import com.uasz.gestion_encadrement_service.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EncadrementRepository extends JpaRepository<Encadrement, Long> {

    boolean existsBySujetIdAndTypeEncadreur(Long sujetId, TypeEncadreur typeEncadreur);

    boolean existsBySujetIdAndEnseignantId(Long sujetId, Long enseignantId);

    long countBySujetIdAndTypeEncadreur(Long sujetId, TypeEncadreur typeEncadreur);

    long countByEnseignantIdAndStatut(Long enseignantId, StatutEncadrement statut);

    List<Encadrement> findByStatut(StatutEncadrement statut);

    List<Encadrement> findBySujetId(Long sujetId);

    List<Encadrement> findByEnseignantId(Long enseignantId);

    List<Encadrement> findByEtudiantId(Long etudiantId);
}