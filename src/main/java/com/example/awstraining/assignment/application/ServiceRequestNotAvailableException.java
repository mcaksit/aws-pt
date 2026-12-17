package com.example.awstraining.assignment.application;

import com.example.awstraining.request.domain.ServiceRequestStatus;

import java.util.UUID;

/**
 * Indicates that a request exists but is not open for a professional to claim.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public class ServiceRequestNotAvailableException extends RuntimeException {

    public ServiceRequestNotAvailableException(UUID requestId, ServiceRequestStatus status) {
        super("Service request " + requestId + " is not available; current status is " + status);
    }

    public ServiceRequestNotAvailableException(UUID requestId) {
        super("Service request " + requestId + " was claimed by another professional");
    }
}
