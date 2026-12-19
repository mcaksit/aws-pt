package com.example.awstraining.request.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate root for a customer's home-service request and its controlled lifecycle.
 * The entity owns request-level invariants so they cannot be bypassed by a controller.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
@Entity
@Table(
        name = "service_requests",
        indexes = @Index(
                name = "idx_service_requests_status_category_created",
                columnList = "status, category, created_at"))
public class ServiceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Store the identity reference, not an ORM relationship, to keep module ownership explicit.
    @NotNull
    @Column(nullable = false, updatable = false)
    private UUID customerId;

    // STRING storage keeps database values readable and avoids ordinal corruption
    // when enum constants are reordered or a new category is inserted later.
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ServiceCategory category;

    @NotBlank
    @Size(max = 2_000)
    @Column(nullable = false, length = 2_000)
    private String description;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String area;

    // Persist the lifecycle name rather than its numeric position for the same stability reason.
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ServiceRequestStatus status;

    // Optimistic locking prevents one user from silently overwriting another user's update.
    @Version
    @Column(nullable = false)
    private long version;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    private Instant submittedAt;

    /** Required by JPA. Application code should use {@link #draft(UUID, ServiceCategory, String, String)}. */
    protected ServiceRequest() {
    }

    private ServiceRequest(UUID customerId, ServiceCategory category, String description, String area) {
        this.customerId = Objects.requireNonNull(customerId, "customerId must not be null");
        this.category = Objects.requireNonNull(category, "category must not be null");
        this.description = requireText(description, "description");
        this.area = requireText(area, "area");
        this.status = ServiceRequestStatus.DRAFT;
    }

    /**
     * Starts a request as a draft so the customer can review it before publication.
     */
    public static ServiceRequest draft(
            UUID customerId,
            ServiceCategory category,
            String description,
            String area) {
        return new ServiceRequest(customerId, category, description, area);
    }

    /**
     * Replaces the customer-editable fields while the request is still private.
     * Status and ownership are intentionally excluded so a generic edit cannot bypass lifecycle rules.
     */
    public void editDraft(ServiceCategory category, String description, String area) {
        if (status != ServiceRequestStatus.DRAFT) {
            throw new DraftModificationNotAllowedException(status);
        }
        this.category = Objects.requireNonNull(category, "category must not be null");
        this.description = requireText(description, "description");
        this.area = requireText(area, "area");
    }

    /**
     * Publishes a draft so eligible service professionals can discover it.
     * Repeating the same submission is safe: an already-open request remains open and
     * keeps its original submission timestamp. Other lifecycle states are still rejected.
     */
    public void submit() {
        if (status == ServiceRequestStatus.OPEN) {
            return;
        }
        transitionFrom(ServiceRequestStatus.DRAFT, ServiceRequestStatus.OPEN);
        this.submittedAt = Instant.now();
    }

    /**
     * Marks an open request as owned after the assignment module wins the claim operation.
     */
    public void markAssigned() {
        transitionFrom(ServiceRequestStatus.OPEN, ServiceRequestStatus.ASSIGNED);
    }

    /**
     * Returns an assigned request to the open pool when its professional releases it.
     */
    public void reopenAfterRelease() {
        transitionFrom(ServiceRequestStatus.ASSIGNED, ServiceRequestStatus.OPEN);
    }

    /**
     * Cancels a request while cancellation is still safe for the initial implementation.
     */
    public void cancel() {
        if (status != ServiceRequestStatus.DRAFT && status != ServiceRequestStatus.OPEN) {
            throw new InvalidRequestTransitionException(status, ServiceRequestStatus.CANCELLED);
        }
        this.status = ServiceRequestStatus.CANCELLED;
    }

    private void transitionFrom(ServiceRequestStatus expected, ServiceRequestStatus target) {
        if (status != expected) {
            throw new InvalidRequestTransitionException(status, target);
        }
        this.status = target;
    }

    /**
     * Initializes technical audit timestamps immediately before the first database INSERT.
     * {@link PrePersist} is used for persistence metadata only; business timestamps such as
     * {@code submittedAt} are set by the business action that actually caused them.
     */
    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * Updates technical modification metadata immediately before JPA sends an SQL UPDATE.
     * {@link PreUpdate} prevents lifecycle methods from duplicating timestamp maintenance,
     * while {@link Version} independently protects the row from lost concurrent updates.
     */
    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public ServiceCategory getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getArea() {
        return area;
    }

    public ServiceRequestStatus getStatus() {
        return status;
    }

    public long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }
}
