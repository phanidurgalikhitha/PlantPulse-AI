package com.plantpulse.backend.controller;

import com.plantpulse.backend.entity.Alert;
import com.plantpulse.backend.entity.Machine;
import com.plantpulse.backend.repository.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DashboardController {
    private final ProductionRecordRepository productionRecords;
    private final MachineRepository machines;
    private final RiskRepository risks;
    private final MaterialRepository materials;
    private final QualityRecordRepository qualityRecords;

    public DashboardController(ProductionRecordRepository productionRecords, MachineRepository machines,
                               RiskRepository risks, MaterialRepository materials, QualityRecordRepository qualityRecords) {
        this.productionRecords=productionRecords; this.machines=machines; this.risks=risks;
        this.materials=materials; this.qualityRecords=qualityRecords;
    }

    @GetMapping({"/dashboard", "/overview"})
    public Map<String, Object> dashboard() {
        double efficiency = productionRecords.findAll().stream()
                .filter(record -> record.getEfficiency() != null)
                .mapToDouble(record -> record.getEfficiency()).average().orElse(87.4);
        long activeRisks = risks.findAll().stream()
                .filter(risk -> risk.getSeverity() != null && !"Low".equals(risk.getSeverity())).count();
        long operationalMachines = machines.findAll().stream()
                .filter(machine -> "Operational".equalsIgnoreCase(machine.getStatus())).count();
        double materialAvailability = materials.findAll().stream()
                .mapToDouble(material -> material.getReorderLevel() == 0 ? 100 :
                        Math.min(100, material.getQuantity() * 100.0 / material.getReorderLevel())).average().orElse(92.8);
        double qualityPass = qualityRecords.findAll().stream()
                .mapToDouble(record -> record.getPassRate()).average().orElse(98.2);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("productionEfficiency", Math.round(efficiency * 10.0) / 10.0);
        response.put("activeRiskCount", activeRisks);
        response.put("operationalMachines", operationalMachines);
        response.put("totalMachines", machines.count());
        response.put("materialAvailability", Math.round(materialAvailability * 10.0) / 10.0);
        response.put("qualityPassRate", Math.round(qualityPass * 10.0) / 10.0);
        response.put("onTimeDelivery", 94.6);
        return response;
    }
}
