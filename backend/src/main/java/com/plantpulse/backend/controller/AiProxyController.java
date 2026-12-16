package com.plantpulse.backend.controller;

import com.plantpulse.backend.service.AiProxyService;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiProxyController {
    private static final Logger logger = LoggerFactory.getLogger(AiProxyController.class);
    private final AiProxyService aiProxyService;

    public AiProxyController(AiProxyService aiProxyService) {
        this.aiProxyService = aiProxyService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<String> analyze(@RequestBody String requestBody) {
        logger.info("Received AI analysis request body: present={}, characters={}",
                requestBody != null && !requestBody.isBlank(),
                requestBody == null ? 0 : requestBody.length());
        return aiProxyService.analyze(requestBody);
    }

    @GetMapping("/risks")
    public ResponseEntity<String> risks(@RequestParam(required = false) String category,
                                        @RequestParam(required = false) String level) {
        return aiProxyService.getRisks(category, level);
    }

    @GetMapping("/recommendations")
    public ResponseEntity<String> recommendations(@RequestParam(required = false) String category,
                                                  @RequestParam(required = false) String priority) {
        return aiProxyService.getRecommendations(category, priority);
    }
}
