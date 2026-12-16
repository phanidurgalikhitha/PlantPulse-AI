package com.plantpulse.backend.service;

import com.plantpulse.backend.entity.ProductionLine;
import com.plantpulse.backend.entity.QualityRecord;
import com.plantpulse.backend.entity.Material;
import com.plantpulse.backend.entity.WorkforceRecord;
import com.plantpulse.backend.entity.CustomerOrder;
import com.plantpulse.backend.repository.MaterialRepository;
import com.plantpulse.backend.repository.QualityRecordRepository;
import com.plantpulse.backend.repository.WorkforceRecordRepository;
import com.plantpulse.backend.repository.CustomerOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.io.IOException;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;

class AiProxyServiceTests {
    private MockRestServiceServer mockServer;
    private AiProxyService aiProxyService;
    private QualityRecordRepository qualityRecordRepository;
    private MaterialRepository materialRepository;
    private WorkforceRecordRepository workforceRecordRepository;
    private CustomerOrderRepository customerOrderRepository;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        qualityRecordRepository = mock(QualityRecordRepository.class);
        materialRepository = mock(MaterialRepository.class);
        workforceRecordRepository = mock(WorkforceRecordRepository.class);
        customerOrderRepository = mock(CustomerOrderRepository.class);
        when(qualityRecordRepository.findAllWithProductionLine()).thenReturn(List.of());
        when(materialRepository.findAll()).thenReturn(List.of());
        when(workforceRecordRepository.findAllWithProductionLine()).thenReturn(List.of());
        when(customerOrderRepository.findAllWithProductionLine()).thenReturn(List.of());
        aiProxyService = new AiProxyService(builder, qualityRecordRepository, materialRepository,
                workforceRecordRepository, customerOrderRepository, JsonMapper.builder().build(),
                "http://127.0.0.1:8000");
    }

    @Test
    void forwardsAnalysisBodyAndReturnsFastApiResponse() {
        String requestBody = "{\"machines\":[{\"machine_id\":\"M-101\",\"production_line\":\"LN-01\",\"status\":\"Operational\",\"temperature_c\":95,\"vibration_mm_s\":18,\"downtime_hours\":8}]}";
        String responseBody = "{\"input_source\":\"submitted\",\"risks\":[]}";
        mockServer.expect(requestTo("http://127.0.0.1:8000/api/analyze"))
                .andExpect(method(POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string(requestBody))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        var response = aiProxyService.analyze(requestBody);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(responseBody, response.getBody());
        mockServer.verify();
    }

    @Test
    void mapsValidDatabaseQualityRecordsAndSkipsMissingOrInvalidMeasurements() {
        String machine = "{\"machines\":[{\"machine_id\":\"M-101\",\"production_line\":\"LN-01\",\"status\":\"Operational\"}]}";
        String expected = """
                {
                  "machines": [{"machine_id": "M-101", "production_line": "LN-01", "status": "Operational"}],
                  "quality": [
                    {"production_line": "Assembly line A · LN-01", "pass_rate": 97.8, "rejected_units": 18},
                    {"production_line": "LN-05", "pass_rate": 99.0, "rejected_units": 2}
                  ]
                }
                """;
        ProductionLine line = new ProductionLine("LN-01", "Assembly line A", "Control modules", "Operational");
        ProductionLine codeOnlyLine = new ProductionLine("LN-05", null, "Final assembly", "Maintenance");
        when(qualityRecordRepository.findAllWithProductionLine()).thenReturn(List.of(
                new QualityRecord(97.8, 18, line),
                new QualityRecord(null, 3, line),
                new QualityRecord(99.1, null, line),
                new QualityRecord(101.0, 0, line),
                new QualityRecord(98.0, 4, null),
                new QualityRecord(99.0, 2, codeOnlyLine)));
        mockServer.expect(requestTo("http://127.0.0.1:8000/api/analyze"))
                .andExpect(method(POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expected))
                .andRespond(withSuccess("{\"risks\":[]}", MediaType.APPLICATION_JSON));

        aiProxyService.analyze(machine);

        verify(qualityRecordRepository).findAllWithProductionLine();
        mockServer.verify();
    }

    @Test
    void mapsExistingMaterialFieldsAndPreservesMachineAndQualityPayloads() {
        String requestBody = """
                {
                  "machines": [{"machine_id": "M-101", "production_line": "LN-01", "status": "Operational"}],
                  "quality": [{"production_line": "Existing line", "pass_rate": 99.0, "rejected_units": 1}]
                }
                """;
        String expected = """
                {
                  "machines": [{"machine_id": "M-101", "production_line": "LN-01", "status": "Operational"}],
                  "quality": [
                    {"production_line": "Existing line", "pass_rate": 99.0, "rejected_units": 1},
                    {"production_line": "Assembly line A · LN-01", "pass_rate": 98.4, "rejected_units": 12}
                  ],
                  "materials": [
                    {"material_name": "Copper alloy", "quantity": 210, "reorder_level": 300, "lead_time_days": 4},
                    {"material_name": "Precision steel", "quantity": 980, "reorder_level": 500, "lead_time_days": 3}
                  ]
                }
                """;
        ProductionLine line = new ProductionLine("LN-01", "Assembly line A", "Control modules", "Operational");
        when(qualityRecordRepository.findAllWithProductionLine())
                .thenReturn(List.of(new QualityRecord(98.4, 12, line)));
        when(materialRepository.findAll()).thenReturn(List.of(
                new Material("MAT-CU-01", "Copper alloy", 210, 300, "Apex Metals", 4),
                new Material("MAT-ST-02", "Precision steel", 980, 500, "Metro Alloys", 3),
                new Material("MAT-PL-03", "Polymer housing", 640, 400, "PolyWorks", null),
                new Material("MAT-NULL-QTY", "Unknown quantity", null, 10, "Supplier", 2),
                new Material("MAT-NULL-REORDER", "Unknown reorder", 10, null, "Supplier", 2),
                new Material("MAT-NEGATIVE", "Invalid stock", -1, 10, "Supplier", 2),
                new Material("MAT-INVALID-LEAD", "Invalid lead", 10, 5, "Supplier", 366),
                new Material("MAT-NO-NAME", null, 10, 5, "Supplier", 2)));
        mockServer.expect(requestTo("http://127.0.0.1:8000/api/analyze"))
                .andExpect(method(POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expected))
                .andRespond(withSuccess("{\"risks\":[]}", MediaType.APPLICATION_JSON));

        aiProxyService.analyze(requestBody);

        verify(qualityRecordRepository).findAllWithProductionLine();
        verify(materialRepository).findAll();
        mockServer.verify();
    }

    @Test
    void mapsValidWorkforceRecordsAndPreservesExistingAnalysisCategories() {
        String requestBody = """
                {
                  "machines": [{"machine_id": "M-101", "production_line": "LN-01", "status": "Operational"}],
                  "quality": [{"production_line": "Existing quality line", "pass_rate": 99.0, "rejected_units": 1}],
                  "materials": [{"material_name": "Existing material", "quantity": 10, "reorder_level": 5}]
                }
                """;
        String expected = """
                {
                  "machines": [{"machine_id": "M-101", "production_line": "LN-01", "status": "Operational"}],
                  "quality": [{"production_line": "Existing quality line", "pass_rate": 99.0, "rejected_units": 1}],
                  "materials": [{"material_name": "Existing material", "quantity": 10, "reorder_level": 5}],
                  "workforce": [
                    {"production_line": "Assembly line A · LN-01", "required_operators": 12, "available_operators": 10},
                    {"production_line": "LN-02", "required_operators": 8, "available_operators": 7}
                  ]
                }
                """;
        ProductionLine line = new ProductionLine("LN-01", "Assembly line A", "Control modules", "Operational");
        ProductionLine codeOnlyLine = new ProductionLine("LN-02", null, "Drive shafts", "Warning");
        when(workforceRecordRepository.findAllWithProductionLine()).thenReturn(List.of(
                new WorkforceRecord(12, 10, line),
                new WorkforceRecord(8, 7, codeOnlyLine),
                new WorkforceRecord(null, 5, line),
                new WorkforceRecord(0, 0, line),
                new WorkforceRecord(10_001, 10, line),
                new WorkforceRecord(10, null, line),
                new WorkforceRecord(10, -1, line),
                new WorkforceRecord(10, 10_001, line),
                new WorkforceRecord(10, 8, null),
                new WorkforceRecord(10, 8, new ProductionLine(null, null, null, null)),
                new WorkforceRecord(10, 8, new ProductionLine("LN-03", "A".repeat(115), null, null))));
        mockServer.expect(requestTo("http://127.0.0.1:8000/api/analyze"))
                .andExpect(method(POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expected, true))
                .andRespond(withSuccess("{\"risks\":[]}", MediaType.APPLICATION_JSON));

        aiProxyService.analyze(requestBody);

        verify(workforceRecordRepository).findAllWithProductionLine();
        mockServer.verify();
    }

    @Test
    void aggregatesOnlyActiveUrgentOrdersByLineAndPreservesExistingCategories() {
        String requestBody = """
                {
                  "machines": [{"machine_id": "M-101", "production_line": "LN-01", "status": "Operational"}],
                  "quality": [{"production_line": "Quality line", "pass_rate": 99.0, "rejected_units": 1}],
                  "materials": [{"material_name": "Copper alloy", "quantity": 210, "reorder_level": 300}],
                  "workforce": [{"production_line": "LN-01", "required_operators": 12, "available_operators": 10}]
                }
                """;
        String expected = """
                {
                  "machines": [{"machine_id": "M-101", "production_line": "LN-01", "status": "Operational"}],
                  "quality": [{"production_line": "Quality line", "pass_rate": 99.0, "rejected_units": 1}],
                  "materials": [{"material_name": "Copper alloy", "quantity": 210, "reorder_level": 300}],
                  "workforce": [{"production_line": "LN-01", "required_operators": 12, "available_operators": 10}],
                  "demand": [
                    {
                      "production_line": "Assembly line A · LN-01",
                      "urgent_orders": 3,
                      "urgent_units": 85,
                      "available_capacity_units": null,
                      "nearest_due_days": -3
                    },
                    {
                      "production_line": "LN-02",
                      "urgent_orders": 1,
                      "urgent_units": 12,
                      "available_capacity_units": null,
                      "nearest_due_days": 4
                    }
                  ]
                }
                """;
        LocalDate today = LocalDate.now();
        ProductionLine line1 = new ProductionLine("LN-01", "Assembly line A", "Control modules", "Operational");
        ProductionLine line2 = new ProductionLine("LN-02", null, "Drive shafts", "Warning");
        when(customerOrderRepository.findAllWithProductionLine()).thenReturn(List.of(
                new CustomerOrder("URG-1", 50, "Urgent", today.minusDays(3), "Scheduled", line1),
                new CustomerOrder("URG-2", 30, " urgent ", today.plusDays(2), " in progress ", line1),
                new CustomerOrder("URG-3", 5, "Urgent", null, "PLANNED", line1),
                new CustomerOrder("URG-4", 12, "Urgent", today.plusDays(4), "Planned", line2),
                new CustomerOrder("STD-1", 300, "Standard", today, "Scheduled", line1),
                new CustomerOrder("DONE-1", 100, "Urgent", today, "Completed", line1),
                new CustomerOrder("CANCEL-1", 100, "Urgent", today, "Cancelled", line1),
                new CustomerOrder("CANCEL-2", 100, "Urgent", today, "Canceled", line1),
                new CustomerOrder("UNKNOWN-1", 100, "Urgent", today, "Archived", line1),
                new CustomerOrder("NO-STATUS", 100, "Urgent", today, null, line1),
                new CustomerOrder("NO-PRIORITY", 100, null, today, "Scheduled", line1),
                new CustomerOrder("NO-QTY", null, "Urgent", today, "Scheduled", line1),
                new CustomerOrder("ZERO-QTY", 0, "Urgent", today, "Scheduled", line1),
                new CustomerOrder("NEG-QTY", -1, "Urgent", today, "Scheduled", line1),
                new CustomerOrder("NO-LINE", 100, "Urgent", today, "Scheduled", null),
                new CustomerOrder("NO-LINE-LABEL", 100, "Urgent", today, "Scheduled",
                        new ProductionLine(null, null, null, null))));
        mockServer.expect(requestTo("http://127.0.0.1:8000/api/analyze"))
                .andExpect(method(POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expected, true))
                .andRespond(withSuccess("{\"risks\":[]}", MediaType.APPLICATION_JSON));

        aiProxyService.analyze(requestBody);

        verify(customerOrderRepository).findAllWithProductionLine();
        mockServer.verify();
    }

    @Test
    void sendsAnalysisBodyOverRealHttpTransport() throws Exception {
        String requestBody = "{\"machines\":[{\"machine_id\":\"M-101\"}]}";
        AtomicReference<byte[]> receivedBody = new AtomicReference<>();
        AtomicReference<String> receivedContentType = new AtomicReference<>();
        HttpServer upstream = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        upstream.createContext("/api/analyze", exchange -> {
            receivedBody.set(exchange.getRequestBody().readAllBytes());
            receivedContentType.set(exchange.getRequestHeaders().getFirst("Content-Type"));
            byte[] responseBody = "{}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", MediaType.APPLICATION_JSON_VALUE);
            exchange.sendResponseHeaders(200, responseBody.length);
            exchange.getResponseBody().write(responseBody);
            exchange.close();
        });
        upstream.start();

        try {
            RestClient.Builder builder = RestClient.builder()
                    .requestFactory(new JdkClientHttpRequestFactory(
                            HttpClient.newBuilder()
                                    .version(HttpClient.Version.HTTP_1_1)
                                    .build()));
            QualityRecordRepository qualityRepository = mock(QualityRecordRepository.class);
            MaterialRepository materialRepository = mock(MaterialRepository.class);
            WorkforceRecordRepository workforceRepository = mock(WorkforceRecordRepository.class);
            CustomerOrderRepository customerOrderRepository = mock(CustomerOrderRepository.class);
            when(qualityRepository.findAllWithProductionLine()).thenReturn(List.of());
            when(materialRepository.findAll()).thenReturn(List.of());
            when(workforceRepository.findAllWithProductionLine()).thenReturn(List.of());
            when(customerOrderRepository.findAllWithProductionLine()).thenReturn(List.of());
            AiProxyService service = new AiProxyService(builder, qualityRepository, materialRepository,
                    workforceRepository, customerOrderRepository,
                    JsonMapper.builder().build(),
                    "http://127.0.0.1:" + upstream.getAddress().getPort());

            var response = service.analyze(requestBody);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertArrayEquals(requestBody.getBytes(StandardCharsets.UTF_8), receivedBody.get());
            assertNotNull(receivedContentType.get());
            assertEquals(MediaType.APPLICATION_JSON,
                    MediaType.parseMediaType(receivedContentType.get()).removeQualityValue());
        } finally {
            upstream.stop(0);
        }
    }

    @Test
    void forwardsRiskFiltersAndUpstreamResponse() {
        String responseBody = "[{\"risk_id\":\"RSK-MAC\"}]";
        mockServer.expect(requestTo("http://127.0.0.1:8000/api/risks?category=Machine%20downtime&level=High"))
                .andExpect(method(GET))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        var response = aiProxyService.getRisks("Machine downtime", "High");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(responseBody, response.getBody());
        mockServer.verify();
    }

    @Test
    void forwardsRecommendationFiltersAndUpstreamStatus() {
        String responseBody = "{\"detail\":\"Invalid priority\"}";
        mockServer.expect(requestTo("http://127.0.0.1:8000/api/recommendations?category=Quality%20deviations&priority=Urgent"))
                .andExpect(method(GET))
                .andRespond(withStatus(HttpStatus.UNPROCESSABLE_ENTITY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(responseBody));

        var response = aiProxyService.getRecommendations("Quality deviations", "Urgent");

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
        assertEquals(responseBody, response.getBody());
        mockServer.verify();
    }

    @Test
    void reportsConnectionFailureAsUnavailable() {
        mockServer.expect(requestTo("http://127.0.0.1:8000/api/risks"))
                .andRespond(withException(new IOException("connection refused")));

        assertThrows(AiServiceUnavailableException.class, () -> aiProxyService.getRisks(null, null));
        mockServer.verify();
    }
}
