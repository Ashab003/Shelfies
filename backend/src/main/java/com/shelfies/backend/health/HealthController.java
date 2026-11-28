package com.shelfies.backend.health;

import com.shelfies.backend.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private final ProductRepository productRepository;
    private final RestTemplate restTemplate;

    @Value("${ai.service.health-url}")
    private String aiHealthUrl;

    //tells if the backend, the database and the Python AI service are up
    @GetMapping
    public ResponseEntity<Map<String, String>> health() {

        boolean dbUp = isDatabaseUp();
        boolean aiUp = isAIServiceUp();

        // LinkedHashMap keeps the keys in this order in the JSON
        Map<String, String> body = new LinkedHashMap<>();
        body.put("status", (dbUp && aiUp) ? "healthy" : "degraded");
        body.put("database", dbUp ? "connected" : "down");
        body.put("aiService", aiUp ? "up" : "down");

        return ResponseEntity.ok(body);
    }

    // Runs a tiny query; if it throws, the DB is not reachable
    private boolean isDatabaseUp() {
        try {
            productRepository.count();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    //Calls Python's /api/health, any error means it's down
    private boolean isAIServiceUp() {
        try {
            restTemplate.getForObject(aiHealthUrl, String.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
