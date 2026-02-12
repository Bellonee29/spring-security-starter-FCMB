package com.security.core.filter;

import com.security.core.jwt.JwtTokenProvider;
import com.security.core.properties.SecurityProperties;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter.
 * 
 * This filter intercepts every HTTP request and:
 * 1. Extracts JWT from Authorization header
 * 2. Validates the JWT
 * 3. Loads user details
 * 4. Sets authentication in SecurityContext
 * 
 * Design Patterns:
 * - Chain of Responsibility: Part of Spring Security filter chain
 * - Template Method: Extends OncePerRequestFilter
 * 
 * Thread Safety:
 * - OncePerRequestFilter ensures execution once per request
 * - SecurityContext is thread-local
 * 
 * Performance Optimization:
 * - Early exit if Authorization header missing
 * - Only load user details if token is valid
 * - Minimal database calls
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsService userDetailsService;
    private final SecurityProperties securityProperties;

    /**
     * Core filter logic executed for each request.
     * 
     * Flow:
     * 1. Extract JWT from header
     * 2. If JWT exists, validate and authenticate
     * 3. Continue filter chain
     *
     * @param request     HTTP request
     * @param response    HTTP response
     * @param filterChain Filter chain
     * @throws ServletException Servlet exception
     * @throws IOException      IO exception
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        
        try {
            // Extract JWT from Authorization header
            String jwt = extractJwtFromRequest(request);

            // If JWT exists and is valid, set authentication
            if (StringUtils.hasText(jwt)) {
                authenticateUser(jwt, request);
            }
        } catch (JwtException e) {
            log.warn("JWT authentication failed: {}", e.getMessage());
        } catch (Exception e) {
            // Log unexpected exceptions
            log.error("Unexpected error during JWT authentication", e);
        }
        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT token from Authorization header.
     * 
     * Expected format: "Bearer <token>"
     *
     * @param request HTTP request
     * @return JWT token or null if not present
     */
    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(securityProperties.getJwt().getHeader());

        if (StringUtils.hasText(bearerToken) && 
            bearerToken.startsWith(securityProperties.getJwt().getTokenPrefix())) {
            return bearerToken.substring(securityProperties.getJwt().getTokenPrefix().length());
        }

        return null;
    }

    /**
     * Authenticate user based on JWT token.
     * 
     * Steps:
     * 1. Extract username from JWT
     * 2. Check if user is not already authenticated
     * 3. Load user details from database
     * 4. Validate token against user details
     * 5. Create authentication object
     * 6. Set authentication in SecurityContext
     *
     * @param jwt     JWT token
     * @param request HTTP request for authentication details
     */
    private void authenticateUser(String jwt, HttpServletRequest request) {
        // Extract username from JWT
        String username = jwtTokenProvider.extractUsername(jwt);

        // Only authenticate if user is not already authenticated
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // Load user details
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // Validate token
            if (jwtTokenProvider.validateToken(jwt, userDetails)) {
                // Create authentication token
                UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                    );

                // Set additional details (IP, session, etc.)
                authentication.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Set authentication in SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);

                log.debug("User '{}' authenticated successfully via JWT", username);
            } else {
                log.warn("Invalid JWT token for user '{}'", username);
            }
        }
    }

    /**
     * Skip filter for public endpoints to improve performance.
     * 
     * This optimization prevents unnecessary JWT processing for public endpoints.
     *
     * @param request HTTP request
     * @return true if filter should not execute
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        
        // Skip filter for public endpoints
        return securityProperties.getPublicEndpoints().stream()
                .anyMatch(pattern -> pathMatches(path, pattern));
    }

    /**
     * Simple Ant-style path matching.
     * 
     * Supports:
     * - Exact match: /api/public/health
     * - Wildcard: /api/public/**
     */
    private boolean pathMatches(String path, String pattern) {
        // Convert Ant pattern to regex
        String regex = pattern
                .replace("**", ".*")
                .replace("*", "[^/]*");
        
        return path.matches(regex);
    }
}
