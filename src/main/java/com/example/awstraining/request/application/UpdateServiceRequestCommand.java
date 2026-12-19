package com.example.awstraining.request.application;

import com.example.awstraining.request.domain.ServiceCategory;

import java.util.Objects;
import java.util.UUID;

/**
 * Carries a complete replacement of customer-editable draft fields and the version last seen by the client.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public record UpdateServiceRequestCommand(
        UUID requestId,
        long version,
        ServiceCategory category,
        String description,
        String area) {

    public UpdateServiceRequestCommand {
        Objects.requireNonNull(requestId, "requestId must not be null");
        Objects.requireNonNull(category, "category must not be null");
    }
}
