package com.sample.app;

import com.sample.app.entity.Role;
import com.sample.app.entity.User;
import com.sample.app.repository.RoleRepository;
import com.sample.app.repository.UserRepository;
import com.security.core.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

/**
 * Base class for integration tests.
 * Sets up test database and common test data.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected RoleRepository roleRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @Autowired
    protected JwtTokenProvider jwtTokenProvider;

    protected User adminUser;
    protected User regularUser;
    protected Role adminRole;
    protected Role userRole;

    protected String adminToken;
    protected String userToken;

    @BeforeEach
    void setUp() {
        // Clean database
        userRepository.deleteAll();
        roleRepository.deleteAll();

        // Create roles
        adminRole = Role.builder()
                .name(Role.ADMIN)
                .description("Administrator role")
                .build();
        adminRole = roleRepository.save(adminRole);

        userRole = Role.builder()
                .name(Role.USER)
                .description("Regular user role")
                .build();
        userRole = roleRepository.save(userRole);

        // Create admin user
        adminUser = User.builder()
                .username("admin")
                .email("admin@test.com")
                .password(passwordEncoder.encode("admin123"))
                .enabled(true)
                .accountNonLocked(true)
                .roles(Set.of(adminRole))
                .build();
        adminUser = userRepository.save(adminUser);

        // Create regular user
        regularUser = User.builder()
                .username("user")
                .email("user@test.com")
                .password(passwordEncoder.encode("user123"))
                .enabled(true)
                .accountNonLocked(true)
                .roles(Set.of(userRole))
                .build();
        regularUser = userRepository.save(regularUser);

        // Generate tokens
        adminToken = generateToken(adminUser);
        userToken = generateToken(regularUser);
    }

    protected String generateToken(User user) {
        org.springframework.security.core.userdetails.User userDetails =
                (org.springframework.security.core.userdetails.User) org.springframework.security.core.userdetails.User.builder()
                    .username(user.getUsername())
                    .password(user.getPassword())
                    .authorities(user.getRoles().stream()
                            .map(role -> role.getName())
                            .toArray(String[]::new))
                    .build();
        
        return jwtTokenProvider.generateToken(userDetails, user.getId());
    }
}
