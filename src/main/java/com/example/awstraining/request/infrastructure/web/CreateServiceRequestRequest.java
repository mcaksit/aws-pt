package com.example.awstraining.request.infrastructure.web;

import com.example.awstraining.request.domain.ServiceCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Defines and validates the public input for creating a service-request draft.
 * Local demos provide the customer ID explicitly. In secure mode it must match
 * the signed JWT subject, preventing callers from creating work as another user.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
public record CreateServiceRequestRequest(
        @NotNull(message = "customerId is required")
        @Schema(description = "Customer creating the request")
        UUID customerId,

        @NotNull(message = "category is required")
        @Schema(description = "Type of home-service work", example = "PLUMBING")
        ServiceCategory category,

        @NotBlank(message = "description is required")
        @Size(max = 2_000, message = "description must contain at most 2000 characters")
        @Schema(description = "Plain-language explanation of the problem", example = "The kitchen tap is leaking under the sink.")
        String description,

        @NotBlank(message = "area is required")
        @Size(max = 120, message = "area must contain at most 120 characters")
        @Schema(description = "General service area; an exact address is intentionally not exposed", example = "North Phoenix")
        String area) {
}
