package com.example.awstraining.request.application;

import java.util.List;

/**
 * Framework-independent page returned by the request persistence port.
 * The application layer therefore does not depend on Spring Data's Page abstraction.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public record OpenServiceRequestPage(
        List<OpenServiceRequestSummary> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    public OpenServiceRequestPage {
        items = List.copyOf(items);
    }
}
