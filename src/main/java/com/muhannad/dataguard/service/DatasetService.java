package com.muhannad.dataguard.service;

import com.muhannad.dataguard.dto.DatasetRequest;
import com.muhannad.dataguard.dto.DatasetResponse;
import com.muhannad.dataguard.exception.ConflictException;
import com.muhannad.dataguard.exception.NotFoundException;
import com.muhannad.dataguard.model.Classification;
import com.muhannad.dataguard.model.Dataset;
import com.muhannad.dataguard.repository.DatasetRepository;
import com.muhannad.dataguard.repository.QualityReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DatasetService {

    private final DatasetRepository datasets;
    private final QualityReportRepository reports;
    private final AuditService audit;

    public DatasetService(DatasetRepository datasets, QualityReportRepository reports, AuditService audit) {
        this.datasets = datasets;
        this.reports = reports;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<DatasetResponse> findAll(Classification classification, String search) {
        List<Dataset> result;
        if (classification != null) {
            result = datasets.findByClassification(classification);
        } else if (search != null && !search.isBlank()) {
            result = datasets.findByNameContainingIgnoreCase(search.trim());
        } else {
            result = datasets.findAll();
        }
        return result.stream().map(DatasetResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DatasetResponse findById(Long id) {
        return DatasetResponse.from(getEntity(id));
    }

    @Transactional
    public DatasetResponse create(DatasetRequest request) {
        if (datasets.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("A dataset named '" + request.name() + "' already exists");
        }
        Dataset dataset = new Dataset();
        apply(dataset, request);
        Dataset saved = datasets.save(dataset);
        audit.log("CREATE", "Dataset", saved.getId(),
                "Created with classification " + saved.getClassification());
        return DatasetResponse.from(saved);
    }

    @Transactional
    public DatasetResponse update(Long id, DatasetRequest request) {
        Dataset dataset = getEntity(id);
        if (!dataset.getName().equalsIgnoreCase(request.name()) && datasets.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("A dataset named '" + request.name() + "' already exists");
        }
        Classification oldClassification = dataset.getClassification();
        apply(dataset, request);
        Dataset saved = datasets.save(dataset);

        String details = oldClassification != saved.getClassification()
                ? "Classification changed from " + oldClassification + " to " + saved.getClassification()
                : "Metadata updated";
        audit.log("UPDATE", "Dataset", saved.getId(), details);
        return DatasetResponse.from(saved);
    }

    @Transactional
    public void delete(Long id) {
        Dataset dataset = getEntity(id);
        reports.deleteByDatasetId(id);
        datasets.delete(dataset);
        audit.log("DELETE", "Dataset", id, "Deleted dataset '" + dataset.getName() + "'");
    }

    Dataset getEntity(Long id) {
        return datasets.findById(id)
                .orElseThrow(() -> new NotFoundException("Dataset " + id + " not found"));
    }

    private void apply(Dataset dataset, DatasetRequest request) {
        dataset.setName(request.name().trim());
        dataset.setDescription(request.description());
        dataset.setOwner(request.owner().trim());
        dataset.setSourceSystem(request.sourceSystem().trim());
        dataset.setClassification(request.classification());
        dataset.setContainsPersonalData(request.containsPersonalData());
    }
}
