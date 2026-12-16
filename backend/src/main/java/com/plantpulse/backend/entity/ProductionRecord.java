package com.plantpulse.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "production_records")
public class ProductionRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate recordDate;
    private Integer targetOutput;
    private Integer actualOutput;
    private Double efficiency;
    @ManyToOne
    @JoinColumn(name = "production_line_id")
    private ProductionLine productionLine;

    protected ProductionRecord() {}
    public ProductionRecord(LocalDate recordDate, Integer targetOutput, Integer actualOutput, ProductionLine line) {
        this.recordDate = recordDate; this.targetOutput = targetOutput; this.actualOutput = actualOutput;
        this.efficiency = targetOutput == 0 ? 0 : (actualOutput * 100.0 / targetOutput);
        this.productionLine = line;
    }
    public Integer getTargetOutput() { return targetOutput; }
    public Integer getActualOutput() { return actualOutput; }
    public LocalDate getRecordDate() { return recordDate; }
    public Double getEfficiency() { return efficiency; }
    public ProductionLine getProductionLine() { return productionLine; }
}
