package com.plantpulse.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "customer_orders")
public class CustomerOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String orderNumber;
    private Integer quantity;
    private String priority;
    private LocalDate dueDate;
    private String status;
    @ManyToOne
    @JoinColumn(name = "production_line_id")
    private ProductionLine productionLine;
    protected CustomerOrder() {}
    public CustomerOrder(String orderNumber, Integer quantity, String priority, LocalDate dueDate, String status, ProductionLine line) {
        this.orderNumber = orderNumber; this.quantity = quantity; this.priority = priority;
        this.dueDate = dueDate; this.status = status; this.productionLine = line;
    }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public Integer getQuantity() { return quantity; }
    public String getOrderNumber() { return orderNumber; }
    public LocalDate getDueDate() { return dueDate; }
    public ProductionLine getProductionLine() { return productionLine; }
}
