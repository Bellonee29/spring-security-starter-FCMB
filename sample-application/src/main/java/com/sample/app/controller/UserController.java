package com.sample.app.controller;

import com.sample.app.dto.request.ChangePasswordRequest;
import com.sample.app.dto.request.UpdateUserRequest;
import com.sample.app.dto.response.ApiResponse;
import com.sample.app.dto.response.UserResponse;
import com.sample.app.service.serviceImpl.IUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;


/**
 * User controller.
 * 
 * Endpoints requiring authentication.
 * Demonstrates authenticated access (JWT required).
 * 
 * Endpoints:
 * - GET /api/user/me: Get current user information
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;

    /**
     * Get current user information.
     *
     * GET /api/user/me
     * Requires: JWT token
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        log.info("Fetching current user: {}", username);

        UserResponse user = userService.getUserByUsername(username);

        return ResponseEntity.ok(ApiResponse.success("Current user retrieved", user));
    }

    /**
     * Update current user profile.
     *
     * PUT /api/user/profile
     * Requires: JWT token
     */
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @Valid @RequestBody UpdateUserRequest request) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        log.info("User {} updating profile", username);

        // Get current user to get ID
        UserResponse currentUser = userService.getUserByUsername(username);
        UserResponse updatedUser = userService.updateUser(currentUser.getId(), request);

        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updatedUser));
    }

    /**
     * Change password for current user.
     *
     * POST /api/user/change-password
     * Requires: JWT token
     */
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        log.info("User {} changing password", username);

        userService.changePassword(username, request);

        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
    }
}
