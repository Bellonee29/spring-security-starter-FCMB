package com.security.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Standard error response format for consistency across all endpoints.
 * 
 * This provides a uniform error structure that includes:
 * - HTTP status code
 * - Error message
 * - Timestamp
 * - Request path
 * - Optional additional details
 * 
 * Benefits:
 * - Consistent API error responses
 * - Easier client-side error handling
 * - Better debugging information
 * - Follows industry best practices
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    private int status;
    private String errorCode;
    private String message;
    @Builder.Default
    private Instant timestamp = Instant.now();
    private String path;
    private Map<String, Object> details;
    private String traceId;

    /**
     * Factory method for creating error response from exception.
     */
    public static ErrorResponse of(int status, String errorCode, String message, String path) {
        return ErrorResponse.builder()
                .status(status)
                .errorCode(errorCode)
                .message(message)
                .path(path)
                .build();
    }

    /**
     * Add a detail to the error response.
     */
    public ErrorResponse addDetail(String key, Object value) {
        if (this.details == null) {
            this.details = new HashMap<>();
        }
        this.details.put(key, value);
        return this;
    }
}
