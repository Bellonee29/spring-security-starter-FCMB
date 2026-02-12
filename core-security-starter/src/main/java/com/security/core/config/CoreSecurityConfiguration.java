package com.security.core.config;

import com.security.core.audit.SecurityAuditInterceptor;
import com.security.core.filter.JwtAuthenticationFilter;
import com.security.core.properties.SecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Core Security Configuration for the Spring Boot Starter.
 * 
 * This configuration provides:
 * - JWT-based stateless authentication
 * - BCrypt password encoding
 * - Method-level security (via @PreAuthorize, @Secured)
 * - CORS configuration
 * - Public endpoint configuration
 * - Security audit logging
 * 
 * Design Patterns:
 * - Builder Pattern: HttpSecurity configuration
 * - Strategy Pattern: Configurable via SecurityProperties
 * - Template Method: SecurityFilterChain customization
 * 
 * Architecture:
 * - Stateless (no sessions)
 * - JWT for authentication
 * - Role-based authorization
 * - Configurable public endpoints
 * 
 * Security Features:
 * - CSRF disabled (stateless API)
 * - Session management disabled
 * - Custom authentication entry point
 * - JWT filter in filter chain
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
@RequiredArgsConstructor
public class CoreSecurityConfiguration implements WebMvcConfigurer {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final SecurityAuditInterceptor securityAuditInterceptor;
    private final SecurityProperties securityProperties;

    /**
     * Configure Security Filter Chain.
     * 
     * Filter chain order:
     * 1. CORS filter
     * 2. CSRF protection (disabled for stateless API)
     * 3. Session management (stateless)
     * 4. JWT authentication filter
     * 5. Authorization filters
     * 
     * @param http HttpSecurity builder
     * @return Configured SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CORS configuration
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                
                // Disable CSRF for stateless API
                .csrf(AbstractHttpConfigurer::disable)
                
                // Stateless session management
                .sessionManagement(session -> 
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                
                // Exception handling
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(401);
                            response.setContentType("application/json");
                            response.getWriter().write(
                                    "{\"status\":401," +
                                    "\"errorCode\":\"UNAUTHORIZED\"," +
                                    "\"message\":\"Authentication required\"}"
                            );
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(403);
                            response.setContentType("application/json");
                            response.getWriter().write(
                                    "{\"status\":403," +
                                    "\"errorCode\":\"FORBIDDEN\"," +
                                    "\"message\":\"Access denied\"}"
                            );
                        })
                )
                
                // Authorization configuration
                .authorizeHttpRequests(auth -> {
                    // Public endpoints
                    securityProperties.getPublicEndpoints().forEach(endpoint ->
                            auth.requestMatchers(endpoint).permitAll()
                                    .requestMatchers("/public/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                    );
                    
                    // All other endpoints require authentication
                    auth.anyRequest().authenticated();
                })
                
                // Add JWT filter before UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Configure CORS.
     * 
     * Allows cross-origin requests from frontend applications.
     * Can be customized via SecurityProperties if needed.
     *
     * @return CORS configuration source
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Allow all origins (customize for production)
        configuration.setAllowedOriginPatterns(List.of("*"));
        
        // Allow common HTTP methods
        configuration.setAllowedMethods(List.of(
                HttpMethod.GET.name(),
                HttpMethod.POST.name(),
                HttpMethod.PUT.name(),
                HttpMethod.DELETE.name(),
                HttpMethod.PATCH.name(),
                HttpMethod.OPTIONS.name()
        ));
        
        // Allow common headers
        configuration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "X-Requested-With",
                "Accept",
                "Origin",
                "Access-Control-Request-Method",
                "Access-Control-Request-Headers"
        ));
        
        // Expose headers to client
        configuration.setExposedHeaders(List.of(
                "Authorization",
                "Content-Disposition"
        ));
        
        // Allow credentials
        configuration.setAllowCredentials(true);
        
        // Cache preflight response for 1 hour
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }

    /**
     * Password encoder bean.
     * 
     * Uses BCrypt with default strength (10 rounds).
     * BCrypt is:
     * - Adaptive (can increase rounds over time)
     * - Salted (prevents rainbow table attacks)
     * - Slow (prevents brute force attacks)
     *
     * @return BCryptPasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Authentication manager bean.
     * 
     * Required for authentication in controllers.
     * Delegates to configured AuthenticationProvider.
     *
     * @param authConfig Authentication configuration
     * @return AuthenticationManager
     * @throws Exception if manager cannot be created
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig
    ) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * Register security audit interceptor.
     * 
     * Logs all authenticated endpoint access.
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        if (securityProperties.isEnableAuditLogging()) {
            registry.addInterceptor(securityAuditInterceptor)
                    .addPathPatterns("/**")
                    .excludePathPatterns(securityProperties.getPublicEndpoints());
        }
    }
}
