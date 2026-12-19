package com.example.awstraining.assignment.infrastructure.web;

import com.example.awstraining.assignment.domain.Assignment;
import com.example.awstraining.assignment.domain.AssignmentStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Exposes the stable assignment API representation without serializing the JPA entity.
 * This prevents persistence-only fields and future internal changes from leaking to clients.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
public record AssignmentResponse(
        UUID assignmentId,
        UUID requestId,
        UUID professionalId,
        AssignmentStatus status,
        Instant claimedAt) {

    public static AssignmentResponse from(Assignment assignment) {
        return new AssignmentResponse(
                assignment.getId(),
                assignment.getRequestId(),
                assignment.getProfessionalId(),
                assignment.getStatus(),
                assignment.getClaimedAt());
    }
}
