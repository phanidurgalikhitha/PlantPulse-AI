package com.plantpulse.backend.controller;

import com.plantpulse.backend.entity.Recommendation;
import com.plantpulse.backend.repository.RecommendationRepository;
import com.plantpulse.backend.service.RiskEngineService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {
    private final RecommendationRepository repository;
    private final RiskEngineService riskEngine;

    public RecommendationController(RecommendationRepository repository, RiskEngineService riskEngine) {
        this.repository=repository; this.riskEngine=riskEngine;
    }

    @GetMapping
    public List<Recommendation> list(@RequestParam(required=false) String priority) {
        return repository.findAll().stream()
                .filter(item -> priority == null || priority.isBlank() || item.getPriority().equalsIgnoreCase(priority))
                .toList();
    }

    @PostMapping("/generate")
    public List<Recommendation> generate() { return riskEngine.generateRecommendations(); }
}
