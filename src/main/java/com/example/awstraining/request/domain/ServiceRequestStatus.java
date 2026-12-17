package com.example.awstraining.request.domain;

/**
 * Represents the controlled lifecycle of a home-service request.
 * Explicit states prevent arbitrary status strings and invalid workflow transitions.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public enum ServiceRequestStatus {
    DRAFT,
    OPEN,
    ASSIGNED,
    SCHEDULED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}
