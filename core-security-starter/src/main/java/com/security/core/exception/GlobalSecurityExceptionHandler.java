package com.security.core.exception;

import com.security.core.model.ErrorResponse;
import com.security.core.properties.SecurityProperties;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Global exception handler for security-related exceptions.
 * 
 * Provides centralized exception handling for:
 * - Authentication failures (401 Unauthorized)
 * - Authorization failures (403 Forbidden)
 * - JWT exceptions
 * - Validation errors
 * - Generic errors
 * 
 * Design Patterns:
 * - Aspect-Oriented Programming: Cross-cutting concern
 * - Template Method: Common error response structure
 * 
 * Best Practices:
 * - Consistent error response format
 * - Appropriate HTTP status codes
 * - Security-conscious error messages (no sensitive info)
 * - Comprehensive logging with trace IDs
 * - Conditional detailed error messages
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalSecurityExceptionHandler {

    private final SecurityProperties securityProperties;

    /**
     * Handle authentication exceptions.
     * 
     * Returns 401 Unauthorized for:
     * - Invalid credentials
     * - Missing authentication
     * - Expired tokens
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            AuthenticationException ex,
            HttpServletRequest request
    ) {
        String message = determineAuthenticationMessage(ex);
        String traceId = generateTraceId();
        
        log.warn("Authentication failed: {} | TraceId: {}", message, traceId);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.UNAUTHORIZED.value())
                .errorCode("AUTH_FAILED")
                .message(message)
                .path(request.getRequestURI())
                .traceId(traceId)
                .build();

        addDetailedErrorIfEnabled(errorResponse, ex);

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(errorResponse);
    }

    /**
     * Handle access denied exceptions.
     * 
     * Returns 403 Forbidden when user lacks required permissions.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            AccessDeniedException ex,
            HttpServletRequest request
    ) {
        String traceId = generateTraceId();
        
        log.warn("Access denied to {} | TraceId: {}", request.getRequestURI(), traceId);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.FORBIDDEN.value())
                .errorCode("ACCESS_DENIED")
                .message("You don't have permission to access this resource")
                .path(request.getRequestURI())
                .traceId(traceId)
                .build();

        addDetailedErrorIfEnabled(errorResponse, ex);

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(errorResponse);
    }

    /**
     * Handle JWT-specific exceptions.
     * 
     * Returns 401 Unauthorized for invalid or expired tokens.
     */
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ErrorResponse> handleJwtException(
            JwtException ex,
            HttpServletRequest request
    ) {
        String traceId = generateTraceId();
        
        log.warn("JWT validation failed: {} | TraceId: {}", ex.getMessage(), traceId);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.UNAUTHORIZED.value())
                .errorCode("INVALID_TOKEN")
                .message("Invalid or expired authentication token")
                .path(request.getRequestURI())
                .traceId(traceId)
                .build();

        addDetailedErrorIfEnabled(errorResponse, ex);

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(errorResponse);
    }

    /**
     * Handle validation errors.
     * 
     * Returns 400 Bad Request with field-specific error messages.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        String traceId = generateTraceId();
        
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            fieldErrors.put(error.getField(), error.getDefaultMessage())
        );

        log.warn("Validation failed: {} | TraceId: {}", fieldErrors, traceId);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode("VALIDATION_FAILED")
                .message("Request validation failed")
                .path(request.getRequestURI())
                .traceId(traceId)
                .build();

        errorResponse.addDetail("fieldErrors", fieldErrors);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    /**
     * Handle user not found exceptions.
     * 
     * Returns 401 instead of 404 to avoid user enumeration attacks.
     */
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUsernameNotFoundException(
            UsernameNotFoundException ex,
            HttpServletRequest request
    ) {
        String traceId = generateTraceId();
        
        log.warn("User not found | TraceId: {}", traceId);

        // Return 401 instead of 404 to prevent user enumeration
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.UNAUTHORIZED.value())
                .errorCode("AUTH_FAILED")
                .message("Invalid credentials")
                .path(request.getRequestURI())
                .traceId(traceId)
                .build();

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(errorResponse);
    }

    /**
     * Handle generic exceptions.
     * 
     * Returns 500 Internal Server Error as a fallback.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex,
            HttpServletRequest request
    ) {
        String traceId = generateTraceId();
        
        log.error("Unexpected error | TraceId: {} | Error: {}", traceId, ex.getMessage(), ex);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .errorCode("INTERNAL_ERROR")
                .message("An unexpected error occurred. Please try again later.")
                .path(request.getRequestURI())
                .traceId(traceId)
                .build();

        addDetailedErrorIfEnabled(errorResponse, ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse);
    }

    /**
     * Determine appropriate authentication error message.
     * 
     * Provides specific messages for different authentication failures
     * while maintaining security (no sensitive information).
     */
    private String determineAuthenticationMessage(AuthenticationException ex) {
        if (ex instanceof BadCredentialsException) {
            return "Invalid credentials";
        } else if (ex instanceof DisabledException) {
            return "Account is disabled";
        } else if (ex instanceof LockedException) {
            return "Account is locked";
        } else {
            return "Authentication failed";
        }
    }

    /**
     * Add detailed error information if enabled.
     * 
     * Only include in non-production environments for security.
     */
    private void addDetailedErrorIfEnabled(ErrorResponse errorResponse, Exception ex) {
        if (securityProperties.isExposeDetailedErrors()) {
            errorResponse.addDetail("exception", ex.getClass().getSimpleName());
            errorResponse.addDetail("detailedMessage", ex.getMessage());
        }
    }

    /**
     * Generate unique trace ID for error correlation.
     * 
     * Useful for:
     * - Debugging
     * - Log correlation
     * - Support ticket reference
     */
    private String generateTraceId() {
        // Try to get existing trace ID from request attributes
        ServletRequestAttributes attributes = 
            (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String existingTraceId = request.getHeader("X-Trace-Id");
            if (existingTraceId != null) {
                return existingTraceId;
            }
        }

        // Generate new trace ID
        return UUID.randomUUID().toString();
    }
}
