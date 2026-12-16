package com.plantpulse.backend.controller;

import com.plantpulse.backend.entity.*;
import com.plantpulse.backend.repository.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OperationsController {
    private final MachineRepository machines;
    private final ProductionRecordRepository productionRecords;
    private final ProductionLineRepository lines;
    private final MaterialRepository materials;
    private final QualityRecordRepository qualityRecords;

    public OperationsController(MachineRepository machines, ProductionRecordRepository productionRecords,
                                ProductionLineRepository lines, MaterialRepository materials,
                                QualityRecordRepository qualityRecords) {
        this.machines=machines; this.productionRecords=productionRecords; this.lines=lines;
        this.materials=materials; this.qualityRecords=qualityRecords;
    }

    @GetMapping("/machines")
    public List<Machine> machines() { return machines.findAll(); }

    @GetMapping("/production")
    public List<ProductionRecord> production() { return productionRecords.findAll(); }

    @GetMapping("/production-lines")
    public List<ProductionLine> productionLines() { return lines.findAll(); }

    @GetMapping("/materials")
    public List<Material> materials() { return materials.findAll(); }

    @GetMapping("/quality")
    public List<QualityRecord> quality() { return qualityRecords.findAll(); }
}
