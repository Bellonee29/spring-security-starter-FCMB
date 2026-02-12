package com.sample.app;

import com.sample.app.entity.Role;
import com.sample.app.entity.User;
import com.sample.app.repository.RoleRepository;
import com.sample.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Data initializer for demo purposes.
 * 
 * Creates initial users and roles when the application starts.
 * 
 * Demo Users:
 * - admin / admin123 (ROLE_ADMIN)
 * - user / user123 (ROLE_USER)
 * 
 * Note: In production, use database migrations (Flyway/Liquibase)
 * instead of CommandLineRunner.
 *
 * @author Senior Backend Engineer
 * @version 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("Initializing demo data...");

        // Create roles if they don't exist
        Role adminRole = createRoleIfNotExists(Role.ADMIN, "Administrator role with full access");
        Role userRole = createRoleIfNotExists(Role.USER, "Standard user role");

        // Create admin user if not exists
        createUserIfNotExists(
                "admin",
                "admin@example.com",
                "admin123",
                Set.of(adminRole)
        );

        // Create regular user if not exists
        createUserIfNotExists(
                "user",
                "user@example.com",
                "user123",
                Set.of(userRole)
        );

        log.info("Demo data initialization completed");
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.info("Demo Credentials:");
        log.info("Admin User: username=admin, password=admin123");
        log.info("Regular User: username=user, password=user123");
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private Role createRoleIfNotExists(String name, String description) {
        return roleRepository.findByName(name)
                .orElseGet(() -> {
                    Role role = Role.builder()
                            .name(name)
                            .description(description)
                            .build();
                    Role saved = roleRepository.save(role);
                    log.info("Created role: {}", name);
                    return saved;
                });
    }

    private void createUserIfNotExists(String username, String email, String password, Set<Role> roles) {
        if (!userRepository.existsByUsername(username)) {
            User user = User.builder()
                    .username(username)
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .roles(roles)
                    .enabled(true)
                    .accountNonLocked(true)
                    .build();
            userRepository.save(user);
            log.info("Created user: {} with roles: {}", username, 
                    roles.stream().map(Role::getName).toList());
        }
    }
}
