package com.muhannad.dataguard.dto;

import com.muhannad.dataguard.model.ColumnQuality;
import com.muhannad.dataguard.model.QualityReport;

import java.time.Instant;
import java.util.List;

public record QualityReportResponse(
        Long id,
        Long datasetId,
        String fileName,
        int totalRows,
        int totalColumns,
        double completeness,
        double uniqueness,
        double validity,
        double overallScore,
        String assessedBy,
        Instant assessedAt,
        List<ColumnQuality> columns
) {
    public static QualityReportResponse from(QualityReport r) {
        return new QualityReportResponse(r.getId(), r.getDataset().getId(), r.getFileName(),
                r.getTotalRows(), r.getTotalColumns(), r.getCompleteness(), r.getUniqueness(),
                r.getValidity(), r.getOverallScore(), r.getAssessedBy(), r.getAssessedAt(),
                List.copyOf(r.getColumns()));
    }
}
