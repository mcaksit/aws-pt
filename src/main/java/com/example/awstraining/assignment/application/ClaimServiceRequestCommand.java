package com.example.awstraining.assignment.application;

import java.util.Objects;
import java.util.UUID;

/**
 * Carries the identifiers required to claim one service request.
 * A command object gives a future REST adapter a stable input boundary without exposing entities.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public record ClaimServiceRequestCommand(UUID requestId, UUID professionalId) {

    public ClaimServiceRequestCommand {
        Objects.requireNonNull(requestId, "requestId must not be null");
        Objects.requireNonNull(professionalId, "professionalId must not be null");
    }
}
