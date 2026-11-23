package com.muhannad.dataguard.model;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * A data asset registered in the catalog, with its metadata and classification level.
 */
@Entity
@Table(name = "datasets")
public class Dataset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(length = 1000)
    private String description;

    /** Business owner responsible for the dataset. */
    @Column(nullable = false, length = 100)
    private String owner;

    /** Source system the data comes from (e.g. ERP, CRM). */
    @Column(nullable = false, length = 100)
    private String sourceSystem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Classification classification;

    /** Whether the dataset contains personal data (relevant for PDPL). */
    @Column(nullable = false)
    private boolean containsPersonalData;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public String getSourceSystem() { return sourceSystem; }
    public void setSourceSystem(String sourceSystem) { this.sourceSystem = sourceSystem; }
    public Classification getClassification() { return classification; }
    public void setClassification(Classification classification) { this.classification = classification; }
    public boolean isContainsPersonalData() { return containsPersonalData; }
    public void setContainsPersonalData(boolean containsPersonalData) { this.containsPersonalData = containsPersonalData; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
