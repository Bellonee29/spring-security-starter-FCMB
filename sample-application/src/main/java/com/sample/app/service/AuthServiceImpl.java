package com.sample.app.service;

import com.sample.app.dto.request.LoginRequest;
import com.sample.app.entity.User;
import com.sample.app.repository.UserRepository;
import com.sample.app.service.serviceImpl.IAuthService;
import com.security.core.jwt.JwtTokenProvider;
import com.security.core.model.AuthenticationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.stream.Collectors;

/**
 * Authentication service.
 * 
 * Handles user authentication and JWT token generation.
 * 
 * Flow:
 * 1. Authenticate credentials via AuthenticationManager
 * 2. Load user from database
 * 3. Generate JWT token
 * 4. Return authentication response
 *
 * @author Senior Backend Engineer
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Authenticate user and generate JWT token.
     *
     * @param loginRequest Login credentials
     * @return Authentication response with JWT token
     */
    @Override
    public AuthenticationResponse login(LoginRequest loginRequest) {
        log.info("Authenticating user: {}", loginRequest.getUsernameOrEmail());

        // Authenticate credentials
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsernameOrEmail(),
                        loginRequest.getPassword()
                )
        );

        // Load user from database
        User user = userRepository.findByUsernameOrEmail(
                loginRequest.getUsernameOrEmail(),
                loginRequest.getUsernameOrEmail()
        ).orElseThrow(() -> new RuntimeException("User not found after authentication"));

        // Generate JWT token
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtTokenProvider.generateToken(userDetails, user.getId());

        log.info("User authenticated successfully: {}", user.getUsername());

        // Build authentication response
        return AuthenticationResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles().stream()
                        .map(role -> role.getName())
                        .collect(Collectors.toSet()))
                .expiresAt(Instant.now().plusMillis(jwtTokenProvider.getExpirationMs()))
                .build();
    }
}
