package com.example.awstraining.request.infrastructure.web;

import com.example.awstraining.request.domain.ServiceCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Defines the editable draft fields and the optimistic version last observed by the client.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public record UpdateServiceRequestRequest(
        @PositiveOrZero(message = "version must be zero or greater")
        @Schema(description = "Version returned by the latest successful read", example = "0")
        long version,

        @NotNull(message = "category is required")
        @Schema(description = "Updated type of work", example = "HEATING")
        ServiceCategory category,

        @NotBlank(message = "description is required")
        @Size(max = 2_000, message = "description must contain at most 2000 characters")
        @Schema(description = "Updated problem description", example = "The heater stops after five minutes.")
        String description,

        @NotBlank(message = "area is required")
        @Size(max = 120, message = "area must contain at most 120 characters")
        @Schema(description = "Updated general service area", example = "Tempe")
        String area) {
}
