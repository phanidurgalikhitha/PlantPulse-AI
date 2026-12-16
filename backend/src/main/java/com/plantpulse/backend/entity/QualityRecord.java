package com.plantpulse.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "quality_records")
public class QualityRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Double passRate;
    private Integer rejectedUnits;
    @ManyToOne
    @JoinColumn(name = "production_line_id")
    private ProductionLine productionLine;
    protected QualityRecord() {}
    public QualityRecord(Double passRate, Integer rejectedUnits, ProductionLine line) {
        this.passRate = passRate; this.rejectedUnits = rejectedUnits; this.productionLine = line;
    }
    public Double getPassRate() { return passRate; }
    public Integer getRejectedUnits() { return rejectedUnits; }
    public ProductionLine getProductionLine() { return productionLine; }
}
