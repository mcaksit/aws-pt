package com.example.awstraining.request.infrastructure.web;

import com.example.awstraining.request.application.OpenServiceRequestPage;

import java.util.List;

/**
 * HTTP pagination envelope for professional open-work discovery.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public record OpenServiceRequestPageResponse(
        List<OpenServiceRequestSummaryResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    public static OpenServiceRequestPageResponse from(OpenServiceRequestPage result) {
        return new OpenServiceRequestPageResponse(
                result.items().stream()
                        .map(OpenServiceRequestSummaryResponse::from)
                        .toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages());
    }
}
