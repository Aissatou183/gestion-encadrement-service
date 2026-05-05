package com.uasz.gestion_encadrement_service.repository;

import com.uasz.gestion_encadrement_service.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface EncadrementRepository extends JpaRepository<Encadrement, Long> {
    List<Encadrement> findBySujetId(Long sujetId);
    List<Encadrement> findByEnseignantId(Long enseignantId);
    List<Encadrement> findByEtudiantId(Long etudiantId);
    List<Encadrement> findByStatut(StatutEncadrement statut);

    boolean existsBySujetIdAndEnseignantId(Long sujetId, Long enseignantId);
    boolean existsBySujetIdAndTypeEncadreur(Long sujetId, TypeEncadreur typeEncadreur);

    long countByEnseignantIdAndStatut(Long enseignantId, StatutEncadrement statut);
}
