package com.muhannad.dataguard.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Result of a data quality assessment run on a CSV file linked to a dataset.
 * Scores are percentages from 0 to 100.
 */
@Entity
@Table(name = "quality_reports")
public class QualityReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dataset_id")
    private Dataset dataset;

    private String fileName;
    private int totalRows;
    private int totalColumns;
    private double completeness;
    private double uniqueness;
    private double validity;
    private double overallScore;
    private String assessedBy;

    @Column(nullable = false, updatable = false)
    private Instant assessedAt;

    @ElementCollection
    @CollectionTable(name = "quality_report_columns", joinColumns = @JoinColumn(name = "report_id"))
    private List<ColumnQuality> columns = new ArrayList<>();

    @PrePersist
    void onCreate() {
        assessedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Dataset getDataset() { return dataset; }
    public void setDataset(Dataset dataset) { this.dataset = dataset; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public int getTotalRows() { return totalRows; }
    public void setTotalRows(int totalRows) { this.totalRows = totalRows; }
    public int getTotalColumns() { return totalColumns; }
    public void setTotalColumns(int totalColumns) { this.totalColumns = totalColumns; }
    public double getCompleteness() { return completeness; }
    public void setCompleteness(double completeness) { this.completeness = completeness; }
    public double getUniqueness() { return uniqueness; }
    public void setUniqueness(double uniqueness) { this.uniqueness = uniqueness; }
    public double getValidity() { return validity; }
    public void setValidity(double validity) { this.validity = validity; }
    public double getOverallScore() { return overallScore; }
    public void setOverallScore(double overallScore) { this.overallScore = overallScore; }
    public String getAssessedBy() { return assessedBy; }
    public void setAssessedBy(String assessedBy) { this.assessedBy = assessedBy; }
    public Instant getAssessedAt() { return assessedAt; }
    public List<ColumnQuality> getColumns() { return columns; }
    public void setColumns(List<ColumnQuality> columns) { this.columns = columns; }
}
