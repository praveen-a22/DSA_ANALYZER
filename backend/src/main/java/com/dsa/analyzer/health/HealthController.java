package com.dsa.analyzer.health;

import com.dsa.analyzer.common.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkHealth() {
        Map<String, Object> healthData = new LinkedHashMap<>();
        healthData.put("status", "UP");
        healthData.put("service", "DSA Analyzer Backend");
        healthData.put("version", "1.0.0");
        healthData.put("profile", activeProfile);
        healthData.put("timestamp", Instant.now().toString());

        return ResponseEntity.ok(ApiResponse.success("Service is healthy and running", healthData));
    }
}
