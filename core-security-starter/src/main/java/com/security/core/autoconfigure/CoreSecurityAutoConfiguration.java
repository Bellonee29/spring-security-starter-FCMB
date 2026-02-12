package com.security.core.autoconfigure;

import com.security.core.audit.SecurityAuditInterceptor;
import com.security.core.audit.SecurityAuditLogger;
import com.security.core.config.CoreSecurityConfiguration;
import com.security.core.exception.GlobalSecurityExceptionHandler;
import com.security.core.filter.JwtAuthenticationFilter;
import com.security.core.jwt.JwtTokenProvider;
import com.security.core.properties.SecurityProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * Auto-configuration for Core Security Starter.
 * 
 * This class is automatically discovered and applied by Spring Boot's
 * auto-configuration mechanism via META-INF/spring.factories.
 * 
 * Components configured:
 * - SecurityProperties (configuration properties)
 * - JwtTokenProvider (JWT utilities)
 * - JwtAuthenticationFilter (JWT filter)
 * - CoreSecurityConfiguration (Security config)
 * - GlobalSecurityExceptionHandler (Exception handling)
 * - SecurityAuditLogger (Audit logging)
 * - SecurityAuditInterceptor (Request interceptor)
 * 
 * Design Patterns:
 * - Auto-configuration Pattern: Spring Boot's convention
 * - Factory Pattern: Bean creation
 * - Conditional Configuration: @ConditionalOnMissingBean
 * 
 * Benefits:
 * - Zero configuration required in consumer applications
 * - All beans can be overridden if needed
 * - Configurable via application.properties/yml
 * - Follows Spring Boot best practices
 * 
 * Activation:
 * - Automatically active when starter is on classpath
 * - Can be disabled via: security.enabled=false
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(SecurityProperties.class)
@ConditionalOnProperty(
        prefix = "security",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
@Import(CoreSecurityConfiguration.class)
public class CoreSecurityAutoConfiguration {

    /**
     * Constructor logging for visibility.
     */
    public CoreSecurityAutoConfiguration() {
        log.info("╔════════════════════════════════════════════════════════════╗");
        log.info("║   Core Security Starter Auto-Configuration Initialized    ║");
        log.info("║   Version: 1.0.0                                           ║");
        log.info("║   Features: JWT Authentication, Role-Based Authorization  ║");
        log.info("╚════════════════════════════════════════════════════════════╝");
    }

    /**
     * JWT Token Provider bean.
     * 
     * Provides JWT generation and validation utilities.
     * Can be overridden by defining a custom bean in the application.
     *
     * @param securityProperties Security configuration properties
     * @return JwtTokenProvider instance
     */
    @Bean
    @ConditionalOnMissingBean
    public JwtTokenProvider jwtTokenProvider(SecurityProperties securityProperties) {
        log.info("Initializing JwtTokenProvider with issuer: {}", 
                securityProperties.getJwt().getIssuer());
        return new JwtTokenProvider(securityProperties);
    }

    /**
     * JWT Authentication Filter bean.
     * 
     * Filter that intercepts requests and validates JWT tokens.
     * Can be overridden by defining a custom bean in the application.
     *
     * @param jwtTokenProvider     JWT utilities
     * @param userDetailsService   User details service from application
     * @param securityProperties   Security configuration properties
     * @return JwtAuthenticationFilter instance
     */
    @Bean
    @ConditionalOnMissingBean
    public JwtAuthenticationFilter jwtAuthenticationFilter(
            JwtTokenProvider jwtTokenProvider,
            org.springframework.security.core.userdetails.UserDetailsService userDetailsService,
            SecurityProperties securityProperties
    ) {
        log.info("Initializing JwtAuthenticationFilter");
        return new JwtAuthenticationFilter(jwtTokenProvider, userDetailsService, securityProperties);
    }

    /**
     * Global Security Exception Handler bean.
     * 
     * Handles all security-related exceptions globally.
     * Can be overridden by defining a custom bean in the application.
     *
     * @param securityProperties Security configuration properties
     * @return GlobalSecurityExceptionHandler instance
     */
    @Bean
    @ConditionalOnMissingBean
    public GlobalSecurityExceptionHandler globalSecurityExceptionHandler(
            SecurityProperties securityProperties
    ) {
        log.info("Initializing GlobalSecurityExceptionHandler");
        return new GlobalSecurityExceptionHandler(securityProperties);
    }

    /**
     * Security Audit Logger bean.
     * 
     * Logs security events for audit trail.
     * Only created if audit logging is enabled.
     *
     * @param securityProperties Security configuration properties
     * @return SecurityAuditLogger instance
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "security", name = "enable-audit-logging", havingValue = "true")
    public SecurityAuditLogger securityAuditLogger(SecurityProperties securityProperties) {
        log.info("Initializing SecurityAuditLogger (audit logging enabled)");
        return new SecurityAuditLogger(securityProperties);
    }

    /**
     * Security Audit Interceptor bean.
     * 
     * Intercepts requests to log authenticated endpoint access.
     * Only created if audit logging is enabled.
     *
     * @param securityAuditLogger Audit logger
     * @return SecurityAuditInterceptor instance
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "security", name = "enable-audit-logging", havingValue = "true")
    public SecurityAuditInterceptor securityAuditInterceptor(SecurityAuditLogger securityAuditLogger) {
        log.info("Initializing SecurityAuditInterceptor (audit logging enabled)");
        return new SecurityAuditInterceptor(securityAuditLogger);
    }
}
