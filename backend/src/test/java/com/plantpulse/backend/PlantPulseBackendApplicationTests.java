package com.plantpulse.backend;

import com.plantpulse.backend.repository.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;

@SpringBootTest
class PlantPulseBackendApplicationTests {

	@Autowired
	private CommandLineRunner initializePlantPulse;
	@Autowired
	private ProductionLineRepository productionLines;
	@Autowired
	private MachineRepository machines;
	@Autowired
	private MaterialRepository materials;
	@Autowired
	private ProductionRecordRepository productionRecords;
	@Autowired
	private QualityRecordRepository qualityRecords;
	@Autowired
	private WorkforceRecordRepository workforceRecords;
	@Autowired
	private CustomerOrderRepository customerOrders;
	@Autowired
	private AlertRepository alerts;
	@Autowired
	private RiskRepository risks;
	@Autowired
	private RecommendationRepository recommendations;

	@Test
	void contextLoads() {
	}

	@Test
	void startupSeedingIsIdempotent() throws Exception {
		long lines = productionLines.count();
		long machineCount = machines.count();
		long materialCount = materials.count();
		long productionCount = productionRecords.count();
		long qualityCount = qualityRecords.count();
		long workforceCount = workforceRecords.count();
		long orderCount = customerOrders.count();
		long alertCount = alerts.count();
		long riskCount = risks.count();
		long recommendationCount = recommendations.count();

		initializePlantPulse.run(new String[0]);
		initializePlantPulse.run(new String[0]);

		Assertions.assertEquals(lines, productionLines.count());
		Assertions.assertEquals(machineCount, machines.count());
		Assertions.assertEquals(materialCount, materials.count());
		Assertions.assertEquals(productionCount, productionRecords.count());
		Assertions.assertEquals(qualityCount, qualityRecords.count());
		Assertions.assertEquals(workforceCount, workforceRecords.count());
		Assertions.assertEquals(orderCount, customerOrders.count());
		Assertions.assertEquals(alertCount, alerts.count());
		Assertions.assertEquals(riskCount, risks.count());
		Assertions.assertEquals(recommendationCount, recommendations.count());
	}

	@Test
	void qualityAnalysisQueryLoadsProductionLines() {
		var records = qualityRecords.findAllWithProductionLine();

		Assertions.assertFalse(records.isEmpty());
		Assertions.assertTrue(records.stream().allMatch(record ->
				record.getPassRate() != null
						&& record.getRejectedUnits() != null
						&& record.getProductionLine() != null));
	}

	@Test
	void workforceAnalysisQueryLoadsProductionLines() {
		var records = workforceRecords.findAllWithProductionLine();

		Assertions.assertFalse(records.isEmpty());
		Assertions.assertTrue(records.stream().allMatch(record ->
				record.getRequiredOperators() != null
						&& record.getAvailableOperators() != null
						&& record.getProductionLine() != null));
	}

	@Test
	void customerOrderAnalysisQueryLoadsProductionLinesAndDueDates() {
		var orders = customerOrders.findAllWithProductionLine();

		Assertions.assertFalse(orders.isEmpty());
		Assertions.assertTrue(orders.stream().allMatch(order ->
				order.getQuantity() != null
						&& order.getDueDate() != null
						&& order.getProductionLine() != null));
	}

	@Test
	void customerOrderAnalysisQueryLoadsProductionLinesAndDueDates() {
		var orders = customerOrders.findAllWithProductionLine();

		Assertions.assertFalse(orders.isEmpty());
		Assertions.assertTrue(orders.stream().allMatch(order ->
				order.getQuantity() != null
						&& order.getDueDate() != null
						&& order.getProductionLine() != null));
	}

}
