package com.muhannad.dataguard.dto;

import com.muhannad.dataguard.model.Classification;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DatasetRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 1000) String description,
        @NotBlank @Size(max = 100) String owner,
        @NotBlank @Size(max = 100) String sourceSystem,
        @NotNull Classification classification,
        boolean containsPersonalData
) {
}
