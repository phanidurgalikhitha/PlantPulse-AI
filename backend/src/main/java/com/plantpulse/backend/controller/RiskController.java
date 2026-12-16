package com.plantpulse.backend.controller;

import com.plantpulse.backend.entity.Risk;
import com.plantpulse.backend.repository.RiskRepository;
import com.plantpulse.backend.service.RiskEngineService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/risks")
public class RiskController {
    private final RiskRepository riskRepository;
    private final RiskEngineService riskEngine;

    public RiskController(RiskRepository riskRepository, RiskEngineService riskEngine) {
        this.riskRepository=riskRepository; this.riskEngine=riskEngine;
    }

    @GetMapping
    public List<Risk> list(@RequestParam(required=false) String category,
                           @RequestParam(required=false) String severity) {
        return riskRepository.findAll().stream()
                .filter(risk -> category == null || category.isBlank() || risk.getCategory().equalsIgnoreCase(category))
                .filter(risk -> severity == null || severity.isBlank() || risk.getSeverity().equalsIgnoreCase(severity))
                .toList();
    }

    @PostMapping("/calculate")
    public List<Risk> calculate() { return riskEngine.calculateAndSaveRisks(); }
}
