package com.security.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Set;

/**
 * Standard authentication response containing JWT and user information.
 * 
 * Returned upon successful authentication.
 * Contains all necessary information for the client to:
 * - Store the JWT for subsequent requests
 * - Display user information
 * - Check user roles and permissions
 * - Handle token expiration
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthenticationResponse {
    private String token;
    @Builder.Default
    private String tokenType = "Bearer";
    private String userId;
    private String username;
    private String email;
    private Set<String> roles;
    private Instant expiresAt;
    @Builder.Default
    private Instant issuedAt = Instant.now();
}
