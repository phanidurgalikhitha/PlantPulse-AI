package com.plantpulse.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "recommendations")
public class Recommendation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(length = 1000)
    private String reason;
    @Column(length = 1000)
    private String expectedBenefit;
    private String priority;
    private String responsibleTeam;

    protected Recommendation() {}
    public Recommendation(String title, String reason, String expectedBenefit, String priority, String responsibleTeam) {
        this.title=title; this.reason=reason; this.expectedBenefit=expectedBenefit;
        this.priority=priority; this.responsibleTeam=responsibleTeam;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getReason() { return reason; }
    public String getExpectedBenefit() { return expectedBenefit; }
    public String getPriority() { return priority; }
    public String getResponsibleTeam() { return responsibleTeam; }
}
