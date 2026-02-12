package com.sample.app.repository;

import com.sample.app.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Role repository for data access.
 * 
 * Provides database operations for Role entity.
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, String> {

    /**
     * Find role by name.
     *
     * @param name Role name (e.g., "ROLE_ADMIN")
     * @return Optional containing role if found
     */
    Optional<Role> findByName(String name);

    /**
     * Check if role exists by name.
     *
     * @param name Role name
     * @return true if exists
     */
    boolean existsByName(String name);
}
