package com.plantpulse.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "materials")
public class Material {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String sku;
    private String name;
    private Integer quantity;
    private Integer reorderLevel;
    private String supplier;
    private Integer leadTimeDays;
    protected Material() {}
    public Material(String sku, String name, Integer quantity, Integer reorderLevel, String supplier, Integer leadTimeDays) {
        this.sku = sku; this.name = name; this.quantity = quantity; this.reorderLevel = reorderLevel;
        this.supplier = supplier; this.leadTimeDays = leadTimeDays;
    }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public Integer getQuantity() { return quantity; }
    public Integer getReorderLevel() { return reorderLevel; }
    public String getSupplier() { return supplier; }
    public Integer getLeadTimeDays() { return leadTimeDays; }
}
