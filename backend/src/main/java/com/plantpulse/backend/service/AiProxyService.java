package com.plantpulse.backend.service;

import com.plantpulse.backend.entity.ProductionLine;
import com.plantpulse.backend.entity.QualityRecord;
import com.plantpulse.backend.entity.Material;
import com.plantpulse.backend.entity.WorkforceRecord;
import com.plantpulse.backend.entity.CustomerOrder;
import com.plantpulse.backend.repository.CustomerOrderRepository;
import com.plantpulse.backend.repository.MaterialRepository;
import com.plantpulse.backend.repository.QualityRecordRepository;
import com.plantpulse.backend.repository.WorkforceRecordRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.net.ProxySelector;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AiProxyService {
    private static final Logger logger = LoggerFactory.getLogger(AiProxyService.class);
    // Only these explicitly active workflow states are eligible; unknown, completed, and cancelled states are excluded.
    private static final Set<String> ACTIVE_ORDER_STATUSES = Set.of("PLANNED", "SCHEDULED", "IN PROGRESS");
    private final RestClient restClient;
    private final QualityRecordRepository qualityRecordRepository;
    private final MaterialRepository materialRepository;
    private final WorkforceRecordRepository workforceRecordRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final ObjectMapper objectMapper;
    private final String upstreamHost;
    private final int upstreamPort;

    public AiProxyService(RestClient.Builder restClientBuilder,
                          QualityRecordRepository qualityRecordRepository,
                          MaterialRepository materialRepository,
                          WorkforceRecordRepository workforceRecordRepository,
                          CustomerOrderRepository customerOrderRepository,
                          ObjectMapper objectMapper,
                          @Value("${plantpulse.ai.base-url:http://127.0.0.1:8000}") String baseUrl) {
        java.net.URI upstreamBaseUri = java.net.URI.create(baseUrl);
        this.upstreamHost = upstreamBaseUri.getHost();
        this.upstreamPort = upstreamBaseUri.getPort();
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.qualityRecordRepository = qualityRecordRepository;
        this.materialRepository = materialRepository;
        this.workforceRecordRepository = workforceRecordRepository;
        this.customerOrderRepository = customerOrderRepository;
        this.objectMapper = objectMapper;
        logger.info("Configured AI upstream origin: scheme={}, host={}, port={}",
                upstreamBaseUri.getScheme(), upstreamHost, upstreamPort);
    }

    public ResponseEntity<String> analyze(String requestBody) {
        String enrichedRequestBody = includeDatabaseRecords(requestBody);
        logger.info("Forwarding AI analysis request to /api/analyze: present={}, characters={}",
                enrichedRequestBody != null && !enrichedRequestBody.isBlank(),
                enrichedRequestBody == null ? 0 : enrichedRequestBody.length());
        return execute(restClient.post()
                .uri("/api/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .body(enrichedRequestBody));
    }

    private String includeDatabaseRecords(String requestBody) {
        if (requestBody == null || requestBody.isBlank()) return requestBody;

        JsonNode request;
        try {
            request = objectMapper.readTree(requestBody);
        } catch (JacksonException exception) {
            logger.warn("Could not add database records to a non-JSON analysis request; forwarding it unchanged");
            return requestBody;
        }
        if (!(request instanceof ObjectNode requestObject)) return requestBody;

        JsonNode existingQuality = requestObject.get("quality");
        if (existingQuality != null && !existingQuality.isNull() && !existingQuality.isArray()) {
            logger.warn("Could not add database quality records because the request quality field is not an array");
            return requestBody;
        }
        JsonNode existingMaterials = requestObject.get("materials");
        if (existingMaterials != null && !existingMaterials.isNull() && !existingMaterials.isArray()) {
            logger.warn("Could not add database material records because the request materials field is not an array");
            return requestBody;
        }
        JsonNode existingWorkforce = requestObject.get("workforce");
        if (existingWorkforce != null && !existingWorkforce.isNull() && !existingWorkforce.isArray()) {
            logger.warn("Could not add database workforce records because the request workforce field is not an array");
            return requestBody;
        }
        JsonNode existingDemand = requestObject.get("demand");
        if (existingDemand != null && !existingDemand.isNull() && !existingDemand.isArray()) {
            logger.warn("Could not add database demand records because the request demand field is not an array");
            return requestBody;
        }

        List<Map<String, Object>> qualityReadings = loadQualityReadings();
        List<Map<String, Object>> materialReadings = loadMaterialReadings();
        List<Map<String, Object>> workforceReadings = loadWorkforceReadings();
        List<Map<String, Object>> demandReadings = loadDemandReadings();
        if (qualityReadings.isEmpty() && materialReadings.isEmpty()
                && workforceReadings.isEmpty() && demandReadings.isEmpty()) {
            return requestBody;
        }

        appendReadings(requestObject, "quality", qualityReadings);
        appendReadings(requestObject, "materials", materialReadings);
        appendReadings(requestObject, "workforce", workforceReadings);
        appendReadings(requestObject, "demand", demandReadings);
        return objectMapper.writeValueAsString(requestObject);
    }

    private void appendReadings(ObjectNode request, String section, List<Map<String, Object>> readings) {
        if (readings.isEmpty()) return;

        JsonNode existing = request.get(section);
        ArrayNode databaseReadings = objectMapper.valueToTree(readings);
        if (existing instanceof ArrayNode existingArray) {
            existingArray.addAll(databaseReadings);
        } else {
            request.set(section, databaseReadings);
        }
    }

    private List<Map<String, Object>> loadQualityReadings() {
        List<Map<String, Object>> readings = new ArrayList<>();
        int skippedRecords = 0;
        for (QualityRecord record : qualityRecordRepository.findAllWithProductionLine()) {
            if (record == null || record.getPassRate() == null || !Double.isFinite(record.getPassRate())
                    || record.getPassRate() < 0 || record.getPassRate() > 100
                    || record.getRejectedUnits() == null || record.getRejectedUnits() < 0) {
                skippedRecords++;
                continue;
            }

            ProductionLine line = record.getProductionLine();
            if (line == null) {
                skippedRecords++;
                continue;
            }
            String lineName = nonBlank(line.getName());
            String lineCode = nonBlank(line.getCode());
            if (lineName == null && lineCode == null) {
                skippedRecords++;
                continue;
            }
            String productionLine = lineName != null && lineCode != null
                    ? lineName + " · " + lineCode
                    : lineName != null ? lineName : lineCode;

            Map<String, Object> reading = new LinkedHashMap<>();
            reading.put("production_line", productionLine);
            reading.put("pass_rate", record.getPassRate());
            reading.put("rejected_units", record.getRejectedUnits());
            readings.add(reading);
        }
        if (skippedRecords > 0) {
            logger.warn("Skipped {} quality record(s) with missing or invalid required analysis fields", skippedRecords);
        }
        return readings;
    }

    private List<Map<String, Object>> loadMaterialReadings() {
        List<Map<String, Object>> readings = new ArrayList<>();
        int skippedRecords = 0;
        for (Material material : materialRepository.findAll()) {
            String name = material == null ? null : nonBlank(material.getName());
            Integer quantity = material == null ? null : material.getQuantity();
            Integer reorderLevel = material == null ? null : material.getReorderLevel();
            Integer leadTimeDays = material == null ? null : material.getLeadTimeDays();
            if (name == null || name.length() > 120
                    || quantity == null || quantity < 0
                    || reorderLevel == null || reorderLevel < 0
                    || leadTimeDays == null || leadTimeDays < 0 || leadTimeDays > 365) {
                skippedRecords++;
                continue;
            }

            Map<String, Object> reading = new LinkedHashMap<>();
            reading.put("material_name", name);
            reading.put("quantity", quantity);
            reading.put("reorder_level", reorderLevel);
            reading.put("lead_time_days", leadTimeDays);
            readings.add(reading);
        }
        if (skippedRecords > 0) {
            logger.warn("Skipped {} material record(s) with missing or invalid required analysis fields", skippedRecords);
        }
        return readings;
    }

    private List<Map<String, Object>> loadWorkforceReadings() {
        List<Map<String, Object>> readings = new ArrayList<>();
        int skippedRecords = 0;
        for (WorkforceRecord record : workforceRecordRepository.findAllWithProductionLine()) {
            Integer requiredOperators = record == null ? null : record.getRequiredOperators();
            Integer availableOperators = record == null ? null : record.getAvailableOperators();
            if (requiredOperators == null || requiredOperators <= 0 || requiredOperators > 10_000
                    || availableOperators == null || availableOperators < 0 || availableOperators > 10_000) {
                skippedRecords++;
                continue;
            }

            ProductionLine line = record.getProductionLine();
            if (line == null) {
                skippedRecords++;
                continue;
            }
            String lineName = nonBlank(line.getName());
            String lineCode = nonBlank(line.getCode());
            if (lineName == null && lineCode == null) {
                skippedRecords++;
                continue;
            }
            String productionLine = lineName != null && lineCode != null
                    ? lineName + " · " + lineCode
                    : lineName != null ? lineName : lineCode;
            if (productionLine.length() > 120) {
                skippedRecords++;
                continue;
            }

            Map<String, Object> reading = new LinkedHashMap<>();
            reading.put("production_line", productionLine);
            reading.put("required_operators", requiredOperators);
            reading.put("available_operators", availableOperators);
            readings.add(reading);
        }
        if (skippedRecords > 0) {
            logger.warn("Skipped {} workforce record(s) with missing or invalid required analysis fields", skippedRecords);
        }
        return readings;
    }

    private List<Map<String, Object>> loadDemandReadings() {
        LocalDate analysisDate = LocalDate.now();
        Map<String, DemandAggregate> demandByLine = new LinkedHashMap<>();
        int skippedRecords = 0;
        for (CustomerOrder order : customerOrderRepository.findAllWithProductionLine()) {
            if (order == null) {
                skippedRecords++;
                continue;
            }
            String status = nonBlank(order.getStatus());
            if (status == null || !ACTIVE_ORDER_STATUSES.contains(status.toUpperCase(Locale.ROOT))) continue;

            String priority = nonBlank(order.getPriority());
            if (priority == null) {
                skippedRecords++;
                continue;
            }
            if (!"URGENT".equalsIgnoreCase(priority)) continue;

            Integer quantity = order.getQuantity();
            if (quantity == null || quantity <= 0) {
                skippedRecords++;
                continue;
            }
            ProductionLine line = order.getProductionLine();
            String lineName = line == null ? null : nonBlank(line.getName());
            String lineCode = line == null ? null : nonBlank(line.getCode());
            if (lineName == null && lineCode == null) {
                skippedRecords++;
                continue;
            }
            String productionLine = lineName != null && lineCode != null
                    ? lineName + " · " + lineCode
                    : lineName != null ? lineName : lineCode;
            if (productionLine.length() > 120) {
                skippedRecords++;
                continue;
            }

            String lineKey = line.getId() == null
                    ? "label:" + productionLine
                    : "id:" + line.getId();
            DemandAggregate aggregate = demandByLine.computeIfAbsent(
                    lineKey, ignored -> new DemandAggregate(productionLine));
            aggregate.urgentOrders++;
            aggregate.urgentUnits += quantity;
            if (order.getDueDate() != null) {
                long dueDays = ChronoUnit.DAYS.between(analysisDate, order.getDueDate());
                if (aggregate.nearestDueDays == null || dueDays < aggregate.nearestDueDays) {
                    aggregate.nearestDueDays = dueDays;
                }
            }
        }
        if (skippedRecords > 0) {
            logger.warn("Skipped {} urgent customer order(s) with missing or invalid analysis fields", skippedRecords);
        }

        List<Map<String, Object>> readings = new ArrayList<>();
        int skippedGroups = 0;
        for (DemandAggregate aggregate : demandByLine.values()) {
            if (aggregate.urgentOrders > 1_000_000 || aggregate.urgentUnits > 10_000_000) {
                skippedGroups++;
                continue;
            }
            Map<String, Object> reading = new LinkedHashMap<>();
            reading.put("production_line", aggregate.productionLine);
            reading.put("urgent_orders", aggregate.urgentOrders);
            reading.put("urgent_units", aggregate.urgentUnits);
            reading.put("available_capacity_units", null);
            reading.put("nearest_due_days", aggregate.nearestDueDays);
            readings.add(reading);
        }
        if (skippedGroups > 0) {
            logger.warn("Skipped {} demand line group(s) exceeding FastAPI analysis limits", skippedGroups);
        }
        if (readings.size() > 500) {
            logger.warn("Omitted database demand analysis because it exceeds FastAPI's 500-line request limit");
            return List.of();
        }
        return readings;
    }

    private String nonBlank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static final class DemandAggregate {
        private final String productionLine;
        private long urgentOrders;
        private long urgentUnits;
        private Long nearestDueDays;

        private DemandAggregate(String productionLine) {
            this.productionLine = productionLine;
        }
    }

    public ResponseEntity<String> getRisks(String category, String level) {
        return execute(restClient.get()
                .uri(uriBuilder -> {
                    var uri = uriBuilder.path("/api/risks");
                    if (category != null) uri.queryParam("category", category);
                    if (level != null) uri.queryParam("level", level);
                    return uri.build();
                }));
    }

    public ResponseEntity<String> getRecommendations(String category, String priority) {
        return execute(restClient.get()
                .uri(uriBuilder -> {
                    var uri = uriBuilder.path("/api/recommendations");
                    if (category != null) uri.queryParam("category", category);
                    if (priority != null) uri.queryParam("priority", priority);
                    return uri.build();
                }));
    }

    private ResponseEntity<String> execute(RestClient.RequestHeadersSpec<?> request) {
        try {
            return request.exchange((clientRequest, clientResponse) -> {
                HttpHeaders headers = new HttpHeaders();
                MediaType contentType = clientResponse.getHeaders().getContentType();
                if (contentType != null) headers.setContentType(contentType);
                String body = new String(clientResponse.getBody().readAllBytes(), StandardCharsets.UTF_8);
                int statusCode = clientResponse.getStatusCode().value();
                String proxyRoute = ProxySelector.getDefault().select(clientRequest.getURI()).stream()
                        .map(proxy -> proxy.type().name())
                        .collect(Collectors.joining(","));
                logger.info("AI upstream response: host={}, port={}, method={}, path={}, proxyRoute={}, requestContentType={}, requestContentLength={}, transferEncoding={}, contentEncoding={}, expect={}, status={}, responseCharacters={}",
                        upstreamHost, upstreamPort, clientRequest.getMethod(),
                        clientRequest.getURI().getPath(), proxyRoute,
                        clientRequest.getHeaders().getContentType(),
                        clientRequest.getHeaders().getContentLength(),
                        clientRequest.getHeaders().getFirst(HttpHeaders.TRANSFER_ENCODING),
                        clientRequest.getHeaders().getFirst(HttpHeaders.CONTENT_ENCODING),
                        clientRequest.getHeaders().getFirst(HttpHeaders.EXPECT),
                        statusCode, body.length());
                return new ResponseEntity<>(body, headers, clientResponse.getStatusCode());
            });
        } catch (ResourceAccessException exception) {
            logger.error("AI upstream request failed before receiving a response: exceptionType={}",
                    exception.getClass().getSimpleName());
            throw new AiServiceUnavailableException(exception);
        }
    }
}
