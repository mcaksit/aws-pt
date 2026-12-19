package com.example.awstraining.assignment.infrastructure.web;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Defines the HTTP request body required to claim a service request.
 * The professional identifier will later come from the authenticated principal;
 * it remains explicit during the initial API phase so the workflow can be exercised.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
public record ClaimServiceRequestRequest(
        @NotNull(message = "professionalId is required") UUID professionalId) {
}
