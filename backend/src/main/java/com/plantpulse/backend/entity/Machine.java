package com.plantpulse.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "machines")
public class Machine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String code;
    private String name;
    private String status;
    private Double temperature;
    private Double vibration;
    private Double downtimeHours;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "production_line_id")
    private ProductionLine productionLine;

    protected Machine() {}
    public Machine(String code, String name, String status, Double temperature, Double vibration, Double downtimeHours, ProductionLine productionLine) {
        this.code = code; this.name = name; this.status = status; this.temperature = temperature;
        this.vibration = vibration; this.downtimeHours = downtimeHours; this.productionLine = productionLine;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getStatus() { return status; }
    public Double getTemperature() { return temperature; }
    public Double getVibration() { return vibration; }
    public Double getDowntimeHours() { return downtimeHours; }
    public ProductionLine getProductionLine() { return productionLine; }
}
