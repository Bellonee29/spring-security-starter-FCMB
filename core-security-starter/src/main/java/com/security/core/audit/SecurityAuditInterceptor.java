package com.security.core.audit;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor for logging authenticated endpoint access.
 * 
 * Automatically logs:
 * - Endpoint accessed
 * - HTTP method
 * - Authenticated user
 * - Request timing
 * 
 * Design Patterns:
 * - Interceptor Pattern: Pre/post request processing
 * - Aspect-Oriented Programming: Cross-cutting concern
 * 
 * Performance:
 * - Minimal overhead
 * - Fast logging without blocking
 * - Optional (can be disabled via configuration)
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityAuditInterceptor implements HandlerInterceptor {

    private final SecurityAuditLogger auditLogger;
    private static final String START_TIME_ATTRIBUTE = "startTime";

    /**
     * Pre-handle: Log endpoint access and start timing.
     */
    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) {
        // Record start time for performance monitoring
        request.setAttribute(START_TIME_ATTRIBUTE, System.currentTimeMillis());

        // Log endpoint access
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            auditLogger.logEndpointAccess(
                    request.getRequestURI(),
                    request.getMethod(),
                    request
            );
        }

        return true;
    }

    /**
     * After completion: Log request timing.
     */
    @Override
    public void afterCompletion(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler,
            Exception ex
    ) {
        Long startTime = (Long) request.getAttribute(START_TIME_ATTRIBUTE);
        
        if (startTime != null) {
            long duration = System.currentTimeMillis() - startTime;
            
            log.debug("Request to {} completed in {}ms with status {}", 
                    request.getRequestURI(), 
                    duration, 
                    response.getStatus());
        }
    }
}
