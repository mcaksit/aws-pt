package com.example.awstraining.request.application;

import com.example.awstraining.request.domain.ServiceCategory;

import java.time.Instant;
import java.util.UUID;

/**
 * Contains only the fields needed to discover open work.
 * Customer identity and the full description stay outside this redacted list view.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public record OpenServiceRequestSummary(
        UUID requestId,
        ServiceCategory category,
        String area,
        Instant createdAt) {
}
