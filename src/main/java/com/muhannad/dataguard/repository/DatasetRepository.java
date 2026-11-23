package com.muhannad.dataguard.repository;

import com.muhannad.dataguard.model.Classification;
import com.muhannad.dataguard.model.Dataset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DatasetRepository extends JpaRepository<Dataset, Long> {

    boolean existsByNameIgnoreCase(String name);

    List<Dataset> findByClassification(Classification classification);

    List<Dataset> findByNameContainingIgnoreCase(String keyword);
}
