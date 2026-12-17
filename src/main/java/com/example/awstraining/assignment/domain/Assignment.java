package com.example.awstraining.assignment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Records a professional claiming and potentially releasing a service request.
 * Keeping assignments separate preserves ownership history instead of overwriting
 * a single professional identifier on the request.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
@Entity
@Table(name = "assignments")
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Module identifiers are stored instead of ORM relationships to avoid hidden coupling.
    @NotNull
    @Column(nullable = false, updatable = false)
    private UUID requestId;

    // This value exists only while the assignment is active. The unique database constraint
    // rejects a second active owner, while released history rows keep NULL and remain valid.
    @Column(name = "active_request_id", unique = true)
    private UUID activeRequestId;

    @NotNull
    @Column(nullable = false, updatable = false)
    private UUID professionalId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AssignmentStatus status;

    @Column(nullable = false, updatable = false)
    private Instant claimedAt;

    private Instant releasedAt;

    // A stale release or update must fail instead of silently overwriting newer ownership data.
    @Version
    @Column(nullable = false)
    private long version;

    /** Required by JPA. Application code should use {@link #claim(UUID, UUID)}. */
    protected Assignment() {
    }

    private Assignment(UUID requestId, UUID professionalId) {
        this.requestId = Objects.requireNonNull(requestId, "requestId must not be null");
        this.activeRequestId = requestId;
        this.professionalId = Objects.requireNonNull(professionalId, "professionalId must not be null");
        this.status = AssignmentStatus.ACTIVE;
        this.claimedAt = Instant.now();
    }

    /**
     * Creates the ownership record after the application layer wins the atomic claim operation.
     */
    public static Assignment claim(UUID requestId, UUID professionalId) {
        return new Assignment(requestId, professionalId);
    }

    /**
     * Closes the current ownership record while preserving it for history and troubleshooting.
     */
    public void release() {
        if (status == AssignmentStatus.RELEASED) {
            throw new AssignmentAlreadyReleasedException();
        }
        this.status = AssignmentStatus.RELEASED;
        this.activeRequestId = null;
        this.releasedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getRequestId() {
        return requestId;
    }

    public UUID getProfessionalId() {
        return professionalId;
    }

    public boolean isActive() {
        return activeRequestId != null;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public Instant getClaimedAt() {
        return claimedAt;
    }

    public Instant getReleasedAt() {
        return releasedAt;
    }

    public long getVersion() {
        return version;
    }
}
