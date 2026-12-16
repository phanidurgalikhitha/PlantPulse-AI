package com.plantpulse.backend.config;

import com.plantpulse.backend.entity.*;
import com.plantpulse.backend.repository.*;
import com.plantpulse.backend.service.RiskEngineService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initializePlantPulse(ProductionLineRepository lines, MachineRepository machines,
                                           ProductionRecordRepository productionRecords, MaterialRepository materials,
                                           QualityRecordRepository qualityRecords, WorkforceRecordRepository workforceRecords,
                                           CustomerOrderRepository orders, AlertRepository alerts,
                                           RiskEngineService riskEngine) {
        return args -> {
            ProductionLine ln1 = lines.findByCode("LN-01").orElseGet(() ->
                    lines.save(new ProductionLine("LN-01", "Assembly line A", "Control modules", "Operational")));
            ProductionLine ln2 = lines.findByCode("LN-02").orElseGet(() ->
                    lines.save(new ProductionLine("LN-02", "Precision machining", "Drive shafts", "Warning")));
            ProductionLine ln3 = lines.findByCode("LN-03").orElseGet(() ->
                    lines.save(new ProductionLine("LN-03", "Packaging line C", "Smart sensors", "Operational")));
            ProductionLine ln4 = lines.findByCode("LN-04").orElseGet(() ->
                    lines.save(new ProductionLine("LN-04", "Casting & finishing", "Pump housings", "Critical")));
            ProductionLine ln5 = lines.findByCode("LN-05").orElseGet(() ->
                    lines.save(new ProductionLine("LN-05", "Quality inspection", "Final assembly", "Maintenance")));

            if (machines.findByCode("MC-101").isEmpty()) machines.save(new Machine("MC-101", "CNC spindle 01", "Warning", 82.0, 4.8, 1.8, ln2));
            if (machines.findByCode("MC-102").isEmpty()) machines.save(new Machine("MC-102", "Assembly robot 03", "Operational", 68.0, 2.1, 0.4, ln1));
            if (machines.findByCode("MC-103").isEmpty()) machines.save(new Machine("MC-103", "Packaging unit 02", "Operational", 64.0, 1.7, 0.2, ln3));
            if (machines.findByCode("MC-104").isEmpty()) machines.save(new Machine("MC-104", "Casting furnace", "Critical", 96.0, 7.2, 3.6, ln4));
            if (machines.findByCode("MC-105").isEmpty()) machines.save(new Machine("MC-105", "Inspection station", "Maintenance", null, null, 2.0, ln5));

            seedProductionRecord(productionRecords, 900, 842, ln1);
            seedProductionRecord(productionRecords, 750, 612, ln2);
            seedProductionRecord(productionRecords, 1200, 1180, ln3);
            seedProductionRecord(productionRecords, 620, 386, ln4);
            seedProductionRecord(productionRecords, 480, 0, ln5);

            if (materials.findBySku("MAT-CU-01").isEmpty()) materials.save(new Material("MAT-CU-01", "Copper alloy", 210, 300, "Apex Metals", 4));
            if (materials.findBySku("MAT-ST-02").isEmpty()) materials.save(new Material("MAT-ST-02", "Precision steel", 980, 500, "Metro Alloys", 3));
            if (materials.findBySku("MAT-PL-03").isEmpty()) materials.save(new Material("MAT-PL-03", "Polymer housing", 640, 400, "PolyWorks", 5));

            seedQualityRecord(qualityRecords, 98.4, 12, ln1);
            seedQualityRecord(qualityRecords, 97.8, 18, ln2);
            seedQualityRecord(qualityRecords, 98.9, 7, ln3);
            seedQualityRecord(qualityRecords, 96.1, 29, ln4);

            seedWorkforceRecord(workforceRecords, 12, 12, ln1);
            seedWorkforceRecord(workforceRecords, 8, 7, ln2);
            seedWorkforceRecord(workforceRecords, 10, 8, ln3);
            seedWorkforceRecord(workforceRecords, 9, 7, ln4);

            if (orders.findByOrderNumber("ORD-2416").isEmpty()) orders.save(new CustomerOrder("ORD-2416", 140, "Urgent", LocalDate.now().plusDays(3), "Scheduled", ln1));
            if (orders.findByOrderNumber("ORD-2417").isEmpty()) orders.save(new CustomerOrder("ORD-2417", 320, "Standard", LocalDate.now().plusDays(8), "Planned", ln3));

            seedAlert(alerts, "ALT-0084", "Spindle vibration exceeds safe threshold", "Machine downtime",
                    "Critical", "Maintenance", "Open", "Precision machining · LN-02",
                    "Vibration sensor recorded 7.2 mm/s for 12 consecutive minutes.");
            seedAlert(alerts, "ALT-0083", "Copper alloy shipment tracking delayed", "Material shortages",
                    "High", "Procurement", "In Progress", "Assembly line A · LN-01",
                    "Supplier ETA moved by 36 hours.");
            seedAlert(alerts, "ALT-0082", "First-piece inspection requested", "Quality deviations",
                    "Medium", "Quality", "Open", "Casting & finishing · LN-04",
                    "Surface finish rejects increased this shift.");
            seedAlert(alerts, "ALT-0081", "Preventive service window confirmed", "Maintenance",
                    "Low", "Maintenance", "Resolved", "Packaging line C · LN-03",
                    "Preventive service completed during the planned break.");

            riskEngine.calculateAndSaveRisks();
            riskEngine.generateRecommendations();
        };
    }

    private void seedProductionRecord(ProductionRecordRepository repository, int target, int actual, ProductionLine line) {
        boolean exists = repository.findAll().stream().anyMatch(record ->
                record.getRecordDate().equals(LocalDate.now())
                        && record.getTargetOutput().equals(target)
                        && record.getActualOutput().equals(actual)
                        && record.getProductionLine() != null
                        && record.getProductionLine().getCode().equals(line.getCode()));
        if (!exists) repository.save(new ProductionRecord(LocalDate.now(), target, actual, line));
    }

    private void seedQualityRecord(QualityRecordRepository repository, double passRate, int rejected, ProductionLine line) {
        boolean exists = repository.findAll().stream().anyMatch(record ->
                record.getPassRate().equals(passRate)
                        && record.getRejectedUnits().equals(rejected)
                        && record.getProductionLine() != null
                        && record.getProductionLine().getCode().equals(line.getCode()));
        if (!exists) repository.save(new QualityRecord(passRate, rejected, line));
    }

    private void seedWorkforceRecord(WorkforceRecordRepository repository, int required, int available, ProductionLine line) {
        boolean exists = repository.findAll().stream().anyMatch(record ->
                record.getRequiredOperators().equals(required)
                        && record.getAvailableOperators().equals(available)
                        && record.getProductionLine() != null
                        && record.getProductionLine().getCode().equals(line.getCode()));
        if (!exists) repository.save(new WorkforceRecord(required, available, line));
    }

    private void seedAlert(AlertRepository repository, String externalId, String title, String category,
                           String severity, String team, String status, String line, String details) {
        if (repository.findByExternalId(externalId).isEmpty()) {
            repository.save(new Alert(externalId, title, category, severity, team, status, line, details));
        }
    }
}
