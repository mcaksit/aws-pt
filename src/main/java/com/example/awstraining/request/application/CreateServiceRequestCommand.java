package com.example.awstraining.request.application;

import com.example.awstraining.request.domain.ServiceCategory;

import java.util.Objects;
import java.util.UUID;

/**
 * Carries the validated input required to start a service-request draft.
 * A command keeps the application boundary independent from HTTP request classes.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
public record CreateServiceRequestCommand(
        UUID customerId,
        ServiceCategory category,
        String description,
        String area) {

    public CreateServiceRequestCommand {
        Objects.requireNonNull(customerId, "customerId must not be null");
        Objects.requireNonNull(category, "category must not be null");
    }
}
