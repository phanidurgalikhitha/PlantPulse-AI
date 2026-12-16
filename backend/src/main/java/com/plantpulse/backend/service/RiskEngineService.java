package com.plantpulse.backend.service;

import com.plantpulse.backend.entity.*;
import com.plantpulse.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class RiskEngineService {
    private final RiskRepository riskRepository;
    private final MachineRepository machineRepository;
    private final MaterialRepository materialRepository;
    private final QualityRecordRepository qualityRepository;
    private final WorkforceRecordRepository workforceRepository;
    private final CustomerOrderRepository orderRepository;
    private final RecommendationRepository recommendationRepository;

    public RiskEngineService(RiskRepository riskRepository, MachineRepository machineRepository,
                             MaterialRepository materialRepository, QualityRecordRepository qualityRepository,
                             WorkforceRecordRepository workforceRepository, CustomerOrderRepository orderRepository,
                             RecommendationRepository recommendationRepository) {
        this.riskRepository=riskRepository; this.machineRepository=machineRepository;
        this.materialRepository=materialRepository; this.qualityRepository=qualityRepository;
        this.workforceRepository=workforceRepository; this.orderRepository=orderRepository;
        this.recommendationRepository=recommendationRepository;
    }

    @Transactional
    public List<Risk> calculateAndSaveRisks() {
        List<Risk> risks = new ArrayList<>();
        Machine highestRiskMachine = machineRepository.findAll().stream()
                .filter(machine -> machine.getVibration() != null && machine.getTemperature() != null)
                .sorted((a,b) -> Double.compare(
                        b.getVibration() + b.getTemperature() / 20.0,
                        a.getVibration() + a.getTemperature() / 20.0))
                .findFirst().orElse(null);
        int machineScore = highestRiskMachine == null ? 20 :
                Math.min(100, 35 + (int)(highestRiskMachine.getVibration() * 7)
                        + (highestRiskMachine.getTemperature() > 85 ? 20 : 0)
                        + (int)(highestRiskMachine.getDowntimeHours() * 5));
        String machineLine = highestRiskMachine == null ? "No line assigned" :
                highestRiskMachine.getProductionLine().getName() + " · " + highestRiskMachine.getProductionLine().getCode();
        risks.add(new Risk("RSK-204", "CNC spindle bearing degradation", "Machine downtime", machineScore,
                severity(machineScore), machineLine,
                "Potential 6-18% production loss or 6-10 hours of unplanned downtime",
                "Schedule a controlled inspection and replace worn components before the next shift.",
                List.of("Vibration exceeds its normal operating range", "Temperature is above baseline", "Downtime trend has increased")));

        List<Material> lowMaterials = materialRepository.findAll().stream()
                .filter(material -> material.getQuantity() <= material.getReorderLevel())
                .toList();
        int materialScore = lowMaterials.isEmpty() ? 38 :
                Math.min(100, 42 + lowMaterials.size() * 12 + lowMaterials.stream().mapToInt(Material::getLeadTimeDays).max().orElse(0));
        risks.add(new Risk("RSK-201", "Copper alloy delivery delay", "Material shortages", materialScore,
                severity(materialScore), "Assembly line A · LN-01",
                "Production may lose 2.5 days of buffer coverage",
                "Expedite open shipments and qualify a secondary supplier.",
                lowMaterials.isEmpty()
                        ? List.of("Inventory is near reorder threshold")
                        : List.of(lowMaterials.size() + " material(s) below reorder level",
                        "Longest supplier lead time is " + lowMaterials.stream().mapToInt(Material::getLeadTimeDays).max().orElse(0) + " days")));

        QualityRecord lowestQuality = qualityRepository.findAll().stream()
                .min((a,b) -> Double.compare(a.getPassRate(), b.getPassRate())).orElse(null);
        int qualityScore = lowestQuality == null ? 35 :
                Math.min(100, 40 + (int)((98.0 - lowestQuality.getPassRate()) * 5) + lowestQuality.getRejectedUnits());
        String qualityLine = lowestQuality == null || lowestQuality.getProductionLine() == null ? "Production network" :
                lowestQuality.getProductionLine().getName() + " · " + lowestQuality.getProductionLine().getCode();
        risks.add(new Risk("RSK-199", "Surface finish defect trend", "Quality deviations", qualityScore,
                severity(qualityScore), qualityLine,
                "Potential increase in scrap and rework rate",
                "Run first-piece inspection and verify finishing tool alignment.",
                List.of("First-pass quality has fallen below the 98% plant target",
                        lowestQuality == null ? "No quality rejects recorded" : lowestQuality.getRejectedUnits() + " units rejected")));

        WorkforceRecord lowestCoverage = workforceRepository.findAll().stream()
                .min((a,b) -> Integer.compare(a.getAvailableOperators(), b.getAvailableOperators())).orElse(null);
        int workforceScore = lowestCoverage == null ? 30 :
                Math.min(100, 25 + Math.max(0, lowestCoverage.getRequiredOperators() - lowestCoverage.getAvailableOperators()) * 12);
        String workforceLine = lowestCoverage == null || lowestCoverage.getProductionLine() == null ? "Production network" :
                lowestCoverage.getProductionLine().getName() + " · " + lowestCoverage.getProductionLine().getCode();
        risks.add(new Risk("RSK-197", "Skilled operator coverage gap", "Workforce shortages", workforceScore,
                severity(workforceScore), workforceLine,
                "Shift handover may reduce throughput or increase overtime",
                "Reallocate cross-trained operators before the next shift.",
                lowestCoverage == null
                        ? List.of("No workforce coverage gap currently configured")
                        : List.of("Available operators: " + lowestCoverage.getAvailableOperators(),
                        "Required operators: " + lowestCoverage.getRequiredOperators())));

        long urgentOrders = orderRepository.findAll().stream()
                .filter(order -> "Urgent".equalsIgnoreCase(order.getPriority()))
                .count();
        int demandScore = (int)Math.min(100, 20 + urgentOrders * 11);
        risks.add(new Risk("RSK-193", "Urgent customer order surge", "Changing customer demand", demandScore,
                severity(demandScore), "Assembly line A · LN-01",
                urgentOrders + " urgent order(s) may require priority capacity",
                "Reserve a controlled production window and confirm material coverage.",
                List.of(urgentOrders + " urgent customer order(s) identified",
                        "Priority allocation is required in the current weekly plan")));

        List<Risk> savedOrExisting = new ArrayList<>();
        for (Risk risk : risks) {
            savedOrExisting.add(riskRepository.findByReferenceId(risk.getReferenceId())
                    .orElseGet(() -> riskRepository.save(risk)));
        }
        return savedOrExisting;
    }

    private String severity(int score) {
        if (score >= 75) return "Critical";
        if (score >= 55) return "High";
        if (score >= 35) return "Medium";
        return "Low";
    }

    @Transactional
    public List<Recommendation> generateRecommendations() {
        List<Recommendation> recommendations = List.of(
                new Recommendation("Inspect the LN-02 spindle assembly",
                        "Vibration and temperature are above the normal operating envelope.",
                        "Avoid an estimated 6-10 hours of unplanned downtime.", "Urgent", "Maintenance"),
                new Recommendation("Expedite copper alloy shipment",
                        "Inventory covers approximately 2.5 days and the supplier has a delayed lead time.",
                        "Protect the assembly schedule and prevent a line stoppage.", "High", "Procurement"),
                new Recommendation("Run a first-piece quality inspection",
                        "Surface finish rejects are trending above the plant quality target.",
                        "Contain the affected batch before it reaches final assembly.", "High", "Quality"),
                new Recommendation("Rebalance certified operator coverage",
                        "A skilled operator gap has been identified for the upcoming shift.",
                        "Maintain planned throughput with minimal overtime.", "Medium", "Operations"),
                new Recommendation("Reserve capacity for urgent orders",
                        "Priority customer orders require protected production capacity.",
                        "Meet requested ship dates without disrupting the weekly plan.", "Medium", "Planning")
        );
        List<Recommendation> savedOrExisting = new ArrayList<>();
        for (Recommendation recommendation : recommendations) {
            savedOrExisting.add(recommendationRepository.findByTitle(recommendation.getTitle())
                    .orElseGet(() -> recommendationRepository.save(recommendation)));
        }
        return savedOrExisting;
    }
}
