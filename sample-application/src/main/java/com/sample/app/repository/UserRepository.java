package com.sample.app.repository;

import com.sample.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * User repository for data access.
 * 
 * Provides database operations for User entity.
 * Spring Data JPA generates implementation automatically.
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, String> {

    /**
     * Find user by username.
     * Used by UserDetailsService for authentication.
     *
     * @param username Username
     * @return Optional containing user if found
     */
    Optional<User> findByUsername(String username);

    /**
     * Find user by email.
     *
     * @param email Email address
     * @return Optional containing user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by username or email.
     * Useful for login where users can use either.
     *
     * @param username Username
     * @param email    Email
     * @return Optional containing user if found
     */
    @Query("SELECT u FROM User u WHERE u.username = :username OR u.email = :email")
    Optional<User> findByUsernameOrEmail(String username, String email);

    /**
     * Check if username exists.
     *
     * @param username Username
     * @return true if exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists.
     *
     * @param email Email
     * @return true if exists
     */
    boolean existsByEmail(String email);
}
