package com.example.awstraining.shared.infrastructure.web;

import java.time.Instant;
import java.util.List;

/**
 * Defines the consistent and user-safe error contract returned by REST adapters.
 * Internal exception names, stack traces, SQL, and provider details are intentionally excluded.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String code,
        String message,
        String path,
        String correlationId,
        String traceId,
        List<FieldViolation> violations) {
}
