package com.muhannad.dataguard.model;

import jakarta.persistence.Embeddable;

/**
 * Quality results for a single column of an uploaded file.
 */
@Embeddable
public class ColumnQuality {

    private String columnName;
    private String detectedType;
    private double completeness;
    private double validity;
    private long distinctValues;

    protected ColumnQuality() {
    }

    public ColumnQuality(String columnName, String detectedType, double completeness, double validity, long distinctValues) {
        this.columnName = columnName;
        this.detectedType = detectedType;
        this.completeness = completeness;
        this.validity = validity;
        this.distinctValues = distinctValues;
    }

    public String getColumnName() { return columnName; }
    public String getDetectedType() { return detectedType; }
    public double getCompleteness() { return completeness; }
    public double getValidity() { return validity; }
    public long getDistinctValues() { return distinctValues; }
}
