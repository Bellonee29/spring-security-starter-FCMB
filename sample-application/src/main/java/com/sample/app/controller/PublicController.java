package com.sample.app.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * Public controller.
 * 
 * Endpoints that don't require authentication.
 * Demonstrates public access (no JWT required).
 * 
 * Endpoints:
 * - GET /api/public/health: Health check endpoint
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/public")
public class PublicController {

    /**
     * Health check endpoint.
     * 
     * Publicly accessible endpoint for service health monitoring.
     * No authentication required.
     * 
     * Example request:
     * GET /api/public/health
     * 
     * Example response:
     * {
     *   "status": "UP",
     *   "timestamp": "2024-02-11T03:40:00Z",
     *   "service": "sample-security-application",
     *   "version": "1.0.0"
     * }
     *
     * @return Health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        log.debug("Health check requested");
        
        Map<String, Object> response = Map.of(
                "status", "UP",
                "timestamp", Instant.now(),
                "service", "sample-security-application",
                "version", "1.0.0"
        );
        
        return ResponseEntity.ok(response);
    }
}
