package com.plantpulse.backend.controller;

import com.plantpulse.backend.dto.AlertRequest;
import com.plantpulse.backend.dto.AlertUpdateRequest;
import com.plantpulse.backend.entity.Alert;
import com.plantpulse.backend.repository.AlertRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    private final AlertRepository repository;

    public AlertController(AlertRepository repository) { this.repository=repository; }

    @GetMapping
    public List<Alert> list(@RequestParam(required=false) String severity,
                            @RequestParam(required=false) String status) {
        return repository.findAll().stream()
                .filter(alert -> severity == null || severity.isBlank() || alert.getSeverity().equalsIgnoreCase(severity))
                .filter(alert -> status == null || status.isBlank() || alert.getStatus().equalsIgnoreCase(status))
                .toList();
    }

    @GetMapping("/{externalId}")
    public Alert get(@PathVariable String externalId) {
        return repository.findByExternalId(externalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Alert create(@Valid @RequestBody AlertRequest request) {
        long next = repository.findAll().stream()
                .map(Alert::getExternalId)
                .map(id -> id.replace("ALT-", ""))
                .mapToInt(value -> { try { return Integer.parseInt(value); } catch(Exception e) { return 0; } })
                .max().orElse(80) + 1;
        String externalId = "ALT-" + String.format("%04d", next);
        Alert alert = new Alert(externalId, request.title(), request.category(), request.severity(),
                request.team(), request.status() == null || request.status().isBlank() ? "Open" : request.status(),
                request.line(), request.detail());
        return repository.save(alert);
    }

    @PatchMapping("/{externalId}")
    public Alert update(@PathVariable String externalId, @RequestBody AlertUpdateRequest request) {
        Alert alert = repository.findByExternalId(externalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found"));
        if (request.team() != null && !request.team().isBlank()) alert.setAssignedTeam(request.team());
        if (request.status() != null && !request.status().isBlank()) alert.setStatus(request.status());
        return repository.save(alert);
    }

    @PatchMapping("/{externalId}/resolve")
    public Alert resolve(@PathVariable String externalId) {
        Alert alert = repository.findByExternalId(externalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found"));
        alert.setStatus("Resolved");
        return repository.save(alert);
    }
}
