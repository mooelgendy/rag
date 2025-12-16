package com.elgendy.rag.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class RootController {

    @GetMapping("/")
    public ResponseEntity<Map<String, String>> root() {
        return ResponseEntity.ok(Map.of(
                "service", "RAG Chat Storage Microservice",
                "version", "0.0.1-SNAPSHOT",
                "health", "/actuator/health",
                "api-docs", "/v3/api-docs",
                "swagger-ui", "/swagger-ui/index.html"
        ));
    }
}

