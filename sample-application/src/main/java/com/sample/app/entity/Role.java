package com.sample.app.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Role entity for authorization.
 * 
 * Represents a role that can be assigned to users.
 * 
 * Common roles:
 * - ROLE_USER: Standard user
 * - ROLE_ADMIN: Administrator
 * - ROLE_MODERATOR: Moderator
 *
 * @author Wajiu Bello Olarewaju
 * @version 1.0.0
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(length = 255)
    private String description;

    /**
     * Role name constants for convenience.
     */
    public static final String USER = "ROLE_USER";
    public static final String ADMIN = "ROLE_ADMIN";
    public static final String MODERATOR = "ROLE_MODERATOR";

}
