package com.example.awstraining.request.infrastructure.web;

import com.example.awstraining.request.application.OpenServiceRequestSummary;
import com.example.awstraining.request.domain.ServiceCategory;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

/**
 * Redacted API representation used while a professional browses open work.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public record OpenServiceRequestSummaryResponse(
        @Schema(description = "Open service-request identifier") UUID requestId,
        @Schema(description = "Type of requested work") ServiceCategory category,
        @Schema(description = "Broad service area") String area,
        @Schema(description = "UTC creation time") Instant createdAt) {

    public static OpenServiceRequestSummaryResponse from(OpenServiceRequestSummary summary) {
        return new OpenServiceRequestSummaryResponse(
                summary.requestId(), summary.category(), summary.area(), summary.createdAt());
    }
}
