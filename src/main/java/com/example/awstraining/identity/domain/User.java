package com.example.awstraining.identity.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Stores the local business profile used to identify an actor and its platform role.
 * Login credentials are not stored here because authentication belongs to the identity provider.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
@Entity(name = "PlatformUser")
@Table(name = "platform_users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private UserRole role;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String displayName;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /** Required by JPA. Application code should use {@link #register(UserRole, String)}. */
    protected User() {
    }

    private User(UserRole role, String displayName) {
        this.role = Objects.requireNonNull(role, "role must not be null");
        this.displayName = requireText(displayName, "displayName");
        this.active = true;
    }

    /**
     * Creates an active local profile for an authenticated platform actor.
     */
    public static User register(UserRole role, String displayName) {
        return new User(role, displayName);
    }

    /**
     * Changes the name shown in the application without changing the external identity.
     */
    public void rename(String displayName) {
        this.displayName = requireText(displayName, "displayName");
    }

    /** Prevents future business actions while preserving historical references to this user. */
    public void deactivate() {
        this.active = false;
    }

    /** Restores a previously disabled business profile. */
    public void reactivate() {
        this.active = true;
    }

    /**
     * Initializes audit timestamps immediately before JPA issues the first SQL INSERT.
     * {@link PrePersist} keeps creation metadata consistent even when persistence happens
     * later than object construction and avoids repeating timestamp code in every factory.
     */
    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * Refreshes the modification timestamp immediately before JPA issues an SQL UPDATE.
     * {@link PreUpdate} centralizes technical audit metadata instead of requiring every
     * business method, such as rename or deactivate, to remember this responsibility.
     */
    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UserRole getRole() {
        return role;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }
}
