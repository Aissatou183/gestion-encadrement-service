package com.uasz.gestion_encadrement_service.repository;

import com.uasz.gestion_encadrement_service.entity.SuiviEncadrement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SuiviEncadrementRepository extends JpaRepository<SuiviEncadrement, Long> {
    List<SuiviEncadrement> findByEncadrementIdOrderByDateSuiviDesc(Long encadrementId);
}
