package com.sample.app.controller;

import com.sample.app.dto.request.LoginRequest;
import com.sample.app.service.serviceImpl.IAuthService;
import com.security.core.model.AuthenticationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication controller.
 * 
 * Endpoints:
 * - POST /api/auth/login: Authenticate user and return JWT
 * 
 * This controller is publicly accessible (configured in security.public-endpoints).
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;

    /**
     * Login endpoint.
     * 
     * Authenticates user credentials and returns JWT token.
     *
     * @param loginRequest Login credentials
     * @return Authentication response with JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("Login request received for: {}", loginRequest.getUsernameOrEmail());
        
        AuthenticationResponse response = authService.login(loginRequest);
        
        return ResponseEntity.ok(response);
    }
}
