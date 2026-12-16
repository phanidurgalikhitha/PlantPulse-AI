package com.plantpulse.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "production_lines")
public class ProductionLine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String code;
    private String name;
    private String product;
    private String status;

    protected ProductionLine() {}
    public ProductionLine(String code, String name, String product, String status) {
        this.code = code; this.name = name; this.product = product; this.status = status;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getProduct() { return product; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
