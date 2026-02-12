package com.sample.app.service;

import com.sample.app.dto.request.ChangePasswordRequest;
import com.sample.app.dto.request.CreateUserRequest;
import com.sample.app.dto.request.UpdateUserRequest;
import com.sample.app.dto.response.UserResponse;
import com.sample.app.entity.User;
import com.sample.app.repository.UserRepository;
import com.sample.app.service.serviceImpl.IUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.sample.app.entity.Role;
import com.sample.app.repository.RoleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * User management service.
 *
 * Handles user-related business logic.
 *
 * @author Senior Backend Engineer
 * @version 1.0.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    @Override
    public List<UserResponse> getAllUsers() {
        log.debug("Fetching all users");
        return userRepository.findAll().stream()
                .map(UserResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Override
    public Page<UserResponse> getAllUsersPaginated(Pageable pageable) {
        log.debug("Fetching users with pagination: {}", pageable);
        return userRepository.findAll(pageable)
                .map(UserResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public UserResponse getUserById(String id) {
        log.debug("Fetching user by ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
        return UserResponse.fromEntity(user);
    }

    @Transactional(readOnly = true)
    @Override
    public UserResponse getUserByUsername(String username) {
        log.debug("Fetching user by username: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return UserResponse.fromEntity(user);
    }

    @Transactional
    @Override
    public UserResponse createUser(CreateUserRequest request) {
        log.info("Creating new user: {}", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists: " + request.getUsername());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists: " + request.getEmail());
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .enabled(true)
                .accountNonLocked(true)
                .build();

        // Assign roles
        if (request.getRoleNames() != null && !request.getRoleNames().isEmpty()) {
            Set<Role> roles = request.getRoleNames().stream()
                    .map(roleName -> roleRepository.findByName(roleName)
                            .orElseThrow(() -> new RuntimeException("Role not found: " + roleName)))
                    .collect(Collectors.toSet());
            user.setRoles(roles);
        } else {
            // Default to ROLE_USER
            Role userRole = roleRepository.findByName(Role.USER)
                    .orElseThrow(() -> new RuntimeException("Default role not found"));
            user.setRoles(Set.of(userRole));
        }

        User savedUser = userRepository.save(user);
        log.info("User created successfully: {}", savedUser.getUsername());

        return UserResponse.fromEntity(savedUser);
    }

    @Transactional
    @Override
    public UserResponse updateUser(String id, UpdateUserRequest request) {
        log.info("Updating user: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));

        if (request.getUsername() != null) {
            if (userRepository.existsByUsername(request.getUsername()) &&
                    !user.getUsername().equals(request.getUsername())) {
                throw new RuntimeException("Username already exists: " + request.getUsername());
            }
            user.setUsername(request.getUsername());
        }

        if (request.getEmail() != null) {
            if (userRepository.existsByEmail(request.getEmail()) &&
                    !user.getEmail().equals(request.getEmail())) {
                throw new RuntimeException("Email already exists: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: {}", updatedUser.getUsername());

        return UserResponse.fromEntity(updatedUser);
    }

    @Transactional
    @Override
    public void deleteUser(String id) {
        log.info("Deleting user: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));

        userRepository.delete(user);
        log.info("User deleted successfully: {}", user.getUsername());
    }

    @Transactional
    @Override
    public UserResponse enableUser(String id) {
        log.info("Enabling user: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));

        user.setEnabled(true);
        User updatedUser = userRepository.save(user);

        log.info("User enabled: {}", updatedUser.getUsername());
        return UserResponse.fromEntity(updatedUser);
    }

    @Transactional
    @Override
    public UserResponse disableUser(String id) {
        log.info("Disabling user: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));

        user.setEnabled(false);
        User updatedUser = userRepository.save(user);

        log.info("User disabled: {}", updatedUser.getUsername());
        return UserResponse.fromEntity(updatedUser);
    }

    @Transactional
    @Override
    public UserResponse lockUser(String id) {
        log.info("Locking user: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));

        user.setAccountNonLocked(false);
        User updatedUser = userRepository.save(user);

        log.info("User locked: {}", updatedUser.getUsername());
        return UserResponse.fromEntity(updatedUser);
    }

    @Transactional
    @Override
    public UserResponse unlockUser(String id) {
        log.info("Unlocking user: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));

        user.setAccountNonLocked(true);
        User updatedUser = userRepository.save(user);

        log.info("User unlocked: {}", updatedUser.getUsername());
        return UserResponse.fromEntity(updatedUser);
    }

    @Transactional
    @Override
    public void changePassword(String username, ChangePasswordRequest request) {
        log.info("Changing password for user: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("Password changed successfully for user: {}", username);
    }
}