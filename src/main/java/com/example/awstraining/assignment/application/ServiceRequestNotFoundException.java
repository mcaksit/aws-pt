package com.example.awstraining.assignment.application;

import java.util.UUID;

/**
 * Indicates that the claim use case cannot find the requested work item.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public class ServiceRequestNotFoundException extends RuntimeException {

    public ServiceRequestNotFoundException(UUID requestId) {
        super("Service request not found: " + requestId);
    }
}
