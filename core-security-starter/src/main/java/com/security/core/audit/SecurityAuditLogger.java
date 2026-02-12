package com.security.core.audit;

import com.security.core.properties.SecurityProperties;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Audit logging service for security events.
 * 
 * Captures and logs:
 * - Authentication attempts (success/failure)
 * - Authorization decisions
 * - Endpoint access
 * - User actions
 * 
 * Log Format:
 * - Structured logging for easy parsing
 * - Includes user, timestamp, action, result
 * - IP address and user agent for forensics
 * 
 * Design Patterns:
 * - Observer Pattern: Observes security events
 * - Strategy Pattern: Configurable via SecurityProperties
 * 
 * Best Practices:
 * - Non-blocking (asynchronous logging could be added)
 * - Structured data for log analysis tools
 * - GDPR/compliance considerations
 * - Tamper-evident (append-only logs)
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityAuditLogger {

    private final SecurityProperties securityProperties;

    /**
     * Log authentication attempt.
     *
     * @param username Username attempting authentication
     * @param success  Whether authentication succeeded
     * @param request  HTTP request for context
     */
    public void logAuthenticationAttempt(String username, boolean success, HttpServletRequest request) {
        if (!securityProperties.isEnableAuditLogging()) {
            return;
        }

        Map<String, Object> auditData = buildBaseAuditData(request);
        auditData.put("event", "AUTHENTICATION");
        auditData.put("username", username);
        auditData.put("result", success ? "SUCCESS" : "FAILURE");

        if (success) {
            log.info("Security Audit: {}", auditData);
        } else {
            log.warn("Security Audit: {}", auditData);
        }
    }

    /**
     * Log authorization check.
     *
     * @param resource Resource being accessed
     * @param action   Action being performed
     * @param granted  Whether access was granted
     * @param request  HTTP request for context
     */
    public void logAuthorizationCheck(String resource, String action, boolean granted, HttpServletRequest request) {
        if (!securityProperties.isEnableAuditLogging()) {
            return;
        }

        Map<String, Object> auditData = buildBaseAuditData(request);
        auditData.put("event", "AUTHORIZATION");
        auditData.put("resource", resource);
        auditData.put("action", action);
        auditData.put("result", granted ? "GRANTED" : "DENIED");

        if (granted) {
            log.info("Security Audit: {}", auditData);
        } else {
            log.warn("Security Audit: {}", auditData);
        }
    }

    /**
     * Log endpoint access.
     *
     * @param endpoint Endpoint being accessed
     * @param method   HTTP method
     * @param request  HTTP request for context
     */
    public void logEndpointAccess(String endpoint, String method, HttpServletRequest request) {
        if (!securityProperties.isEnableAuditLogging()) {
            return;
        }

        Map<String, Object> auditData = buildBaseAuditData(request);
        auditData.put("event", "ENDPOINT_ACCESS");
        auditData.put("endpoint", endpoint);
        auditData.put("method", method);

        log.info("Security Audit: {}", auditData);
    }

    /**
     * Log security event with custom data.
     *
     * @param eventType   Type of security event
     * @param customData  Additional event-specific data
     * @param request     HTTP request for context
     */
    public void logSecurityEvent(String eventType, Map<String, Object> customData, HttpServletRequest request) {
        if (!securityProperties.isEnableAuditLogging()) {
            return;
        }

        Map<String, Object> auditData = buildBaseAuditData(request);
        auditData.put("event", eventType);
        auditData.putAll(customData);

        log.info("Security Audit: {}", auditData);
    }

    /**
     * Build base audit data common to all events.
     *
     * @param request HTTP request for context
     * @return Base audit data map
     */
    private Map<String, Object> buildBaseAuditData(HttpServletRequest request) {
        Map<String, Object> data = new HashMap<>();
        
        data.put("timestamp", Instant.now().toString());
        data.put("user", getCurrentUsername());
        data.put("ipAddress", getClientIpAddress(request));
        data.put("userAgent", request.getHeader("User-Agent"));
        data.put("requestId", request.getRequestId());

        return data;
    }

    /**
     * Get current authenticated username.
     *
     * @return Username or "anonymous" if not authenticated
     */
    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        
        return "anonymous";
    }

    /**
     * Extract client IP address from request.
     * 
     * Handles X-Forwarded-For header for proxied requests.
     *
     * @param request HTTP request
     * @return Client IP address
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            // X-Forwarded-For can contain multiple IPs, first one is the client
            return xForwardedFor.split(",")[0].trim();
        }
        
        return request.getRemoteAddr();
    }
}
