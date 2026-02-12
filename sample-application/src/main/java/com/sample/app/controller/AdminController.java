package com.sample.app.controller;

import com.sample.app.dto.request.CreateUserRequest;
import com.sample.app.dto.request.UpdateUserRequest;
import com.sample.app.dto.response.ApiResponse;
import com.sample.app.dto.response.UserResponse;
import com.sample.app.entity.Role;
import com.sample.app.service.serviceImpl.IUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Admin controller for user management.
 *
 * All endpoints require ROLE_ADMIN.
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final IUserService iUserService;

    /**
     * Get all users.
     *
     * GET /api/admin/users?page=0&size=10&sort=username,asc
     * Requires: ROLE_ADMIN
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "username") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        log.info("Admin fetching all users - page: {}, size: {}", page, size);

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<UserResponse> users = iUserService.getAllUsersPaginated(pageable);

        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", users));
    }

    /**
     * Get all users (non-paginated).
     *
     * GET /api/admin/users/all
     * Requires: ROLE_ADMIN
     */
    @GetMapping("/users/all")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsersNonPaginated() {
        log.info("Admin fetching all users (non-paginated)");

        List<UserResponse> users = iUserService.getAllUsers();

        return ResponseEntity.ok(ApiResponse.success(
                String.format("Retrieved %d users", users.size()),
                users
        ));
    }

    /**
     * Get user by ID.
     *
     * GET /api/admin/users/{id}
     * Requires: ROLE_ADMIN
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable String id) {
        log.info("Admin fetching user by ID: {}", id);

        UserResponse user = iUserService.getUserById(id);

        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
    }

    /**
     * Create new user.
     *
     * POST /api/admin/users
     * Requires: ROLE_ADMIN
     */
    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request) {

        log.info("Admin creating new user: {}", request.getUsername());

        UserResponse user = iUserService.createUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", user));
    }

    /**
     * Update user.
     *
     * PUT /api/admin/users/{id}
     * Requires: ROLE_ADMIN
     */
    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserRequest request) {

        log.info("Admin updating user: {}", id);

        UserResponse user = iUserService.updateUser(id, request);

        return ResponseEntity.ok(ApiResponse.success("User updated successfully", user));
    }

    /**
     * Delete user.
     *
     * DELETE /api/admin/users/{id}
     * Requires: ROLE_ADMIN
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable String id) {
        log.info("Admin deleting user: {}", id);

        iUserService.deleteUser(id);

        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }

    /**
     * Enable user.
     *
     * PUT /api/admin/users/{id}/enable
     * Requires: ROLE_ADMIN
     */
    @PutMapping("/users/{id}/enable")
    public ResponseEntity<ApiResponse<UserResponse>> enableUser(@PathVariable String id) {
        log.info("Admin enabling user: {}", id);

        UserResponse user = iUserService.enableUser(id);

        return ResponseEntity.ok(ApiResponse.success("User enabled successfully", user));
    }

    /**
     * Disable user.
     *
     * PUT /api/admin/users/{id}/disable
     * Requires: ROLE_ADMIN
     */
    @PutMapping("/users/{id}/disable")
    public ResponseEntity<ApiResponse<UserResponse>> disableUser(@PathVariable String id) {
        log.info("Admin disabling user: {}", id);

        UserResponse user = iUserService.disableUser(id);

        return ResponseEntity.ok(ApiResponse.success("User disabled successfully", user));
    }

    /**
     * Lock user account.
     *
     * PUT /api/admin/users/{id}/lock
     * Requires: ROLE_ADMIN
     */
    @PutMapping("/users/{id}/lock")
    public ResponseEntity<ApiResponse<UserResponse>> lockUser(@PathVariable String id) {
        log.info("Admin locking user: {}", id);

        UserResponse user = iUserService.lockUser(id);

        return ResponseEntity.ok(ApiResponse.success("User locked successfully", user));
    }

    /**
     * Unlock user account.
     *
     * PUT /api/admin/users/{id}/unlock
     * Requires: ROLE_ADMIN
     */
    @PutMapping("/users/{id}/unlock")
    public ResponseEntity<ApiResponse<UserResponse>> unlockUser(@PathVariable String id) {
        log.info("Admin unlocking user: {}", id);

        UserResponse user = iUserService.unlockUser(id);

        return ResponseEntity.ok(ApiResponse.success("User unlocked successfully", user));
    }

    /**
     * Get system statistics (admin dashboard).
     *
     * GET /api/admin/stats
     * Requires: ROLE_ADMIN
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemStats() {
        log.info("Admin fetching system statistics");

        List<UserResponse> allUsers = iUserService.getAllUsers();

        long totalUsers = allUsers.size();
        long enabledUsers = allUsers.stream().filter(UserResponse::getEnabled).count();
        long disabledUsers = totalUsers - enabledUsers;
        long lockedUsers = allUsers.stream().filter(u -> !u.getAccountNonLocked()).count();

        Map<String, Object> stats = Map.of(
                "totalUsers", totalUsers,
                "enabledUsers", enabledUsers,
                "disabledUsers", disabledUsers,
                "lockedUsers", lockedUsers,
                "adminUsers", allUsers.stream()
                        .filter(u -> u.getRoles().contains(Role.ADMIN))
                        .count(),
                "regularUsers", allUsers.stream()
                        .filter(u -> u.getRoles().contains(Role.USER))
                        .count()
        );

        return ResponseEntity.ok(ApiResponse.success("Statistics retrieved successfully", stats));
    }
}