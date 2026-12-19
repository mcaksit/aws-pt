package com.example.awstraining.request.infrastructure.web;

import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.domain.ServiceRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

/**
 * Represents a service request without exposing the persistence entity directly.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
public record ServiceRequestResponse(
        @Schema(description = "Generated service-request identifier") UUID requestId,
        @Schema(description = "Customer who owns the draft") UUID customerId,
        @Schema(description = "Type of requested work") ServiceCategory category,
        @Schema(description = "Customer-provided problem description") String description,
        @Schema(description = "General service area") String area,
        @Schema(description = "Current lifecycle state", example = "DRAFT") ServiceRequestStatus status,
        @Schema(description = "Optimistic-lock version") long version,
        @Schema(description = "UTC creation time") Instant createdAt,
        @Schema(description = "UTC last-modification time") Instant updatedAt,
        @Schema(description = "UTC publication time; null while the request is a draft") Instant submittedAt) {

    public static ServiceRequestResponse from(ServiceRequest request) {
        return new ServiceRequestResponse(
                request.getId(),
                request.getCustomerId(),
                request.getCategory(),
                request.getDescription(),
                request.getArea(),
                request.getStatus(),
                request.getVersion(),
                request.getCreatedAt(),
                request.getUpdatedAt(),
                request.getSubmittedAt());
    }
}
