package com.muhannad.dataguard.service;

import com.muhannad.dataguard.dto.QualityReportResponse;
import com.muhannad.dataguard.exception.NotFoundException;
import com.muhannad.dataguard.model.ColumnQuality;
import com.muhannad.dataguard.model.Dataset;
import com.muhannad.dataguard.model.QualityReport;
import com.muhannad.dataguard.repository.QualityReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class QualityService {

    private final DatasetService datasetService;
    private final QualityReportRepository reports;
    private final AuditService audit;
    private final CsvQualityAnalyzer analyzer = new CsvQualityAnalyzer();

    public QualityService(DatasetService datasetService, QualityReportRepository reports, AuditService audit) {
        this.datasetService = datasetService;
        this.reports = reports;
        this.audit = audit;
    }

    @Transactional
    public QualityReportResponse assess(Long datasetId, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a non-empty CSV file");
        }
        String fileName = file.getOriginalFilename() == null ? "upload.csv" : file.getOriginalFilename();
        if (!fileName.toLowerCase().endsWith(".csv")) {
            throw new IllegalArgumentException("Only .csv files are supported");
        }

        Dataset dataset = datasetService.getEntity(datasetId);

        CsvQualityAnalyzer.Result result;
        try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)) {
            result = analyzer.analyze(reader);
        }

        QualityReport report = new QualityReport();
        report.setDataset(dataset);
        report.setFileName(fileName);
        report.setTotalRows(result.totalRows());
        report.setTotalColumns(result.totalColumns());
        report.setCompleteness(result.completeness());
        report.setUniqueness(result.uniqueness());
        report.setValidity(result.validity());
        report.setOverallScore(result.overallScore());
        report.setAssessedBy(AuditService.currentUser());
        report.setColumns(result.columns().stream()
                .map(c -> new ColumnQuality(c.name(), c.detectedType(), c.completeness(), c.validity(), c.distinctValues()))
                .toList());

        QualityReport saved = reports.save(report);
        audit.log("ASSESS", "Dataset", datasetId,
                "Quality assessment of '" + fileName + "' scored " + result.overallScore() + "%");
        return QualityReportResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<QualityReportResponse> history(Long datasetId) {
        datasetService.getEntity(datasetId);
        return reports.findByDatasetIdOrderByAssessedAtDesc(datasetId).stream()
                .map(QualityReportResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public QualityReportResponse findReport(Long reportId) {
        return reports.findById(reportId)
                .map(QualityReportResponse::from)
                .orElseThrow(() -> new NotFoundException("Report " + reportId + " not found"));
    }
}
