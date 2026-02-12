package com.security.core.jwt;

import com.security.core.properties.SecurityProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Production-grade JWT utility service.
 * 
 * Responsibilities:
 * - Generate signed JWTs with user claims
 * - Validate JWT signatures and expiration
 * - Extract claims from JWTs
 * - Handle JWT exceptions gracefully
 * 
 * Security Features:
 * - HMAC-SHA512 signature algorithm
 * - Configurable secret key
 * - Token expiration
 * - Issuer and audience validation
 * - Comprehensive exception handling
 * 
 * Design Patterns:
 * - Strategy Pattern: Configurable via SecurityProperties
 * - Factory Pattern: Token generation
 * - Template Method: Claim extraction
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final SecurityProperties securityProperties;

    /**
     * Generate signing key from configured secret.
     * Uses HMAC-SHA algorithm for maximum security.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = securityProperties.getJwt().getSecret()
                .getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Generate JWT token for authenticated user.
     * 
     * Token contains:
     * - Subject (username)
     * - User ID
     * - Roles
     * - Issued at timestamp
     * - Expiration timestamp
     * - Issuer
     * - Audience
     *
     * @param userDetails Authenticated user details
     * @param userId      User ID
     * @return Signed JWT token
     */
    public String generateToken(UserDetails userDetails, String userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("roles", extractRoles(userDetails));
        
        return createToken(claims, userDetails.getUsername());
    }

    /**
     * Generate JWT token with custom claims.
     * 
     * Allows for extensibility when additional claims are needed.
     *
     * @param username    Subject of the token
     * @param userId      User ID
     * @param customClaims Additional claims
     * @return Signed JWT token
     */
    public String generateToken(String username, String userId, Map<String, Object> customClaims) {
        Map<String, Object> claims = new HashMap<>(customClaims);
        claims.put("userId", userId);
        
        return createToken(claims, username);
    }

    /**
     * Core token creation logic.
     * 
     * Uses JWT builder pattern to create a signed token.
     */
    private String createToken(Map<String, Object> claims, String subject) {
        Instant now = Instant.now();
        Instant expiration = now.plusMillis(securityProperties.getJwt().getExpirationMs());

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuer(securityProperties.getJwt().getIssuer())
                .audience().add(securityProperties.getJwt().getAudience()).and()
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(getSigningKey(), Jwts.SIG.HS512)
                .compact();
    }

    /**
     * Extract username from JWT token.
     *
     * @param token JWT token
     * @return Username (subject)
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extract user ID from JWT token.
     *
     * @param token JWT token
     * @return User ID
     */
    public String extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("userId", String.class));
    }

    /**
     * Extract roles from JWT token.
     *
     * @param token JWT token
     * @return Set of role names
     */
    @SuppressWarnings("unchecked")
    public Set<String> extractRoles(String token) {
        return extractClaim(token, claims -> {
            Object roles = claims.get("roles");
            if (roles instanceof Set) {
                return (Set<String>) roles;
            }
            return Set.of();
        });
    }

    /**
     * Extract expiration date from JWT token.
     *
     * @param token JWT token
     * @return Expiration date
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Generic claim extraction using function.
     * 
     * Template Method Pattern: Defines the algorithm for claim extraction.
     *
     * @param token          JWT token
     * @param claimsResolver Function to extract specific claim
     * @param <T>            Claim type
     * @return Extracted claim
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extract all claims from JWT token.
     * 
     * Handles JWT parsing exceptions and logs them appropriately.
     *
     * @param token JWT token
     * @return All claims
     * @throws JwtException if token is invalid
     */
    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .requireIssuer(securityProperties.getJwt().getIssuer())
                    .requireAudience(securityProperties.getJwt().getAudience())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            log.warn("JWT token has expired: {}", e.getMessage());
            throw e;
        } catch (UnsupportedJwtException e) {
            log.error("Unsupported JWT token: {}", e.getMessage());
            throw e;
        } catch (MalformedJwtException e) {
            log.error("Malformed JWT token: {}", e.getMessage());
            throw e;
        } catch (SignatureException e) {
            log.error("Invalid JWT signature: {}", e.getMessage());
            throw e;
        } catch (IllegalArgumentException e) {
            log.error("JWT token compact of handler are invalid: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Validate JWT token.
     * 
     * Checks:
     * - Token is not expired
     * - Username matches
     * - Signature is valid (verified during parsing)
     *
     * @param token       JWT token
     * @param userDetails User details to validate against
     * @return true if valid, false otherwise
     */
    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
        } catch (JwtException e) {
            log.error("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Check if JWT token is expired.
     *
     * @param token JWT token
     * @return true if expired, false otherwise
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Extract roles from UserDetails.
     */
    private Set<String> extractRoles(UserDetails userDetails) {
        return userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }

    /**
     * Get token expiration time in milliseconds.
     *
     * @return Expiration time in milliseconds
     */
    public long getExpirationMs() {
        return securityProperties.getJwt().getExpirationMs();
    }
}
