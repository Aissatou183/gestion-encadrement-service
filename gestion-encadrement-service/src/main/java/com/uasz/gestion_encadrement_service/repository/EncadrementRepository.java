package com.uasz.gestion_encadrement_service.repository;

import com.uasz.gestion_encadrement_service.entity.Encadrement;
import com.uasz.gestion_encadrement_service.entity.StatutEncadrement;
import com.uasz.gestion_encadrement_service.entity.TypeEncadreur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EncadrementRepository extends JpaRepository<Encadrement, Long> {

    List<Encadrement> findBySujetId(Long sujetId);

    List<Encadrement> findByEnseignantId(Long enseignantId);

    List<Encadrement> findByEtudiantId(Long etudiantId);

    List<Encadrement> findByStatut(StatutEncadrement statut);

    boolean existsBySujetIdAndEnseignantId(Long sujetId, Long enseignantId);

    boolean existsBySujetIdAndTypeEncadreur(Long sujetId, TypeEncadreur typeEncadreur);

    long countByEnseignantIdAndStatut(Long enseignantId, StatutEncadrement statut);
}