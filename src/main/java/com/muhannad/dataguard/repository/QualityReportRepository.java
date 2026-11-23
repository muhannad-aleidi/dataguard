package com.muhannad.dataguard.repository;

import com.muhannad.dataguard.model.QualityReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QualityReportRepository extends JpaRepository<QualityReport, Long> {

    List<QualityReport> findByDatasetIdOrderByAssessedAtDesc(Long datasetId);

    void deleteByDatasetId(Long datasetId);
}
