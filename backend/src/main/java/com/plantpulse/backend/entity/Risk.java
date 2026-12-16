package com.plantpulse.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "risks")
public class Risk {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String referenceId;
    private String title;
    private String category;
    private Integer score;
    private String severity;
    private String affectedLine;
    @Column(length = 1000)
    private String businessImpact;
    @Column(length = 1000)
    private String recommendedAction;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "risk_factors", joinColumns = @JoinColumn(name = "risk_id"))
    @Column(name = "factor", length = 500)
    private List<String> contributingFactors = new ArrayList<>();
    private LocalDateTime calculatedAt;

    protected Risk() {}
    public Risk(String referenceId, String title, String category, Integer score, String severity,
                String affectedLine, String businessImpact, String recommendedAction, List<String> factors) {
        this.referenceId=referenceId; this.title=title; this.category=category; this.score=score;
        this.severity=severity; this.affectedLine=affectedLine; this.businessImpact=businessImpact;
        this.recommendedAction=recommendedAction; this.contributingFactors=factors;
        this.calculatedAt=LocalDateTime.now();
    }
    public Long getId() { return id; }
    public String getReferenceId() { return referenceId; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public Integer getScore() { return score; }
    public String getSeverity() { return severity; }
    public String getAffectedLine() { return affectedLine; }
    public String getBusinessImpact() { return businessImpact; }
    public String getRecommendedAction() { return recommendedAction; }
    public List<String> getContributingFactors() { return contributingFactors; }
}
