package com.muhannad.dataguard.dto;

import com.muhannad.dataguard.model.Classification;
import com.muhannad.dataguard.model.Dataset;

import java.time.Instant;

public record DatasetResponse(
        Long id,
        String name,
        String description,
        String owner,
        String sourceSystem,
        Classification classification,
        boolean containsPersonalData,
        Instant createdAt,
        Instant updatedAt
) {
    public static DatasetResponse from(Dataset d) {
        return new DatasetResponse(d.getId(), d.getName(), d.getDescription(), d.getOwner(),
                d.getSourceSystem(), d.getClassification(), d.isContainsPersonalData(),
                d.getCreatedAt(), d.getUpdatedAt());
    }
}
