package com.plantpulse.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "workforce_records")
public class WorkforceRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Integer requiredOperators;
    private Integer availableOperators;
    @ManyToOne
    @JoinColumn(name = "production_line_id")
    private ProductionLine productionLine;
    protected WorkforceRecord() {}
    public WorkforceRecord(Integer required, Integer available, ProductionLine line) {
        this.requiredOperators = required; this.availableOperators = available; this.productionLine = line;
    }
    public Integer getRequiredOperators() { return requiredOperators; }
    public Integer getAvailableOperators() { return availableOperators; }
    public ProductionLine getProductionLine() { return productionLine; }
}
