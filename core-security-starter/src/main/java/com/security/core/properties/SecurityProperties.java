package com.security.core.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

/**
 * Configuration properties for the security starter.
 * 
 * This class enables externalized configuration of security settings
 * following the Spring Boot configuration properties pattern.
 * 
 * Example usage in application.yml:
 * <pre>
 * security:
 *   jwt:
 *     secret: your-secret-key-min-256-bits
 *     expiration-ms: 3600000
 *     issuer: my-application
 *   public-endpoints:
 *     - /api/public/**
 *     - /api/auth/**
 * </pre>
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Data
@Validated
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {

    /**
     * JWT-specific configuration properties.
     */
    private Jwt jwt = new Jwt();

    /**
     * List of public endpoints that don't require authentication.
     * Supports Ant-style path patterns.
     */
    private List<String> publicEndpoints = new ArrayList<>(List.of(
            "/api/public/**",
            "/api/auth/**",
            "/actuator/health",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html"
    ));

    /**
     * Enable/disable request logging for security events.
     */
    private boolean enableAuditLogging = true;

    /**
     * Enable/disable detailed security exception messages.
     * Should be false in production for security reasons.
     */
    private boolean exposeDetailedErrors = false;

    @Data
    public static class Jwt {

        /**
         * Secret key for JWT signing. Must be at least 256 bits (32 bytes).
         * Should be stored securely (e.g., environment variable, secrets manager).
         */
        @NotBlank(message = "JWT secret key must not be blank")
        private String secret;

        /**
         * JWT token expiration time in milliseconds.
         * Default: 1 hour (3,600,000 ms)
         */
        @Min(value = 60000, message = "JWT expiration must be at least 60 seconds")
        private long expirationMs = 3600000L; // 1 hour

        /**
         * JWT issuer claim.
         */
        @NotBlank(message = "JWT issuer must not be blank")
        private String issuer = "spring-security-starter";

        /**
         * JWT audience claim.
         */
        private String audience = "spring-security-starter-api";

        /**
         * Header name for JWT token.
         */
        private String header = "Authorization";

        /**
         * Token prefix (e.g., "Bearer ").
         */
        private String tokenPrefix = "Bearer ";
    }
}
