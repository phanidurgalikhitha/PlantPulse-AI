package com.plantpulse.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alerts")
public class Alert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String externalId;
    @Column(nullable = false)
    private String title;
    private String category;
    private String severity;
    private String assignedTeam;
    private String status;
    private String affectedLine;
    @Column(length = 2000)
    private String details;
    private LocalDateTime createdAt;

    protected Alert() {}
    public Alert(String externalId, String title, String category, String severity, String assignedTeam,
                 String status, String affectedLine, String details) {
        this.externalId=externalId; this.title=title; this.category=category; this.severity=severity;
        this.assignedTeam=assignedTeam; this.status=status; this.affectedLine=affectedLine;
        this.details=details; this.createdAt=LocalDateTime.now();
    }
    public Long getId() { return id; }
    public String getExternalId() { return externalId; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getSeverity() { return severity; }
    public String getAssignedTeam() { return assignedTeam; }
    public String getStatus() { return status; }
    public String getAffectedLine() { return affectedLine; }
    public String getDetails() { return details; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setAssignedTeam(String assignedTeam) { this.assignedTeam=assignedTeam; }
    public void setStatus(String status) { this.status=status; }
}
