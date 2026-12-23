package com.example.awstraining.assignment.infrastructure.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Defines the HTTP request body required to claim a service request.
 * Local demos provide the professional identifier explicitly. In secure mode it
 * must match the signed JWT subject, preventing one professional impersonating another.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
public record ClaimServiceRequestRequest(
        @Schema(
                description = "Identifier of the professional claiming the request",
                example = "2de5f6b7-51db-45af-a323-c6c26556ed14",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "professionalId is required") UUID professionalId) {
}
