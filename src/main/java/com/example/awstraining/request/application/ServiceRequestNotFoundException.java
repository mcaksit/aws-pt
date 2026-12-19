package com.example.awstraining.request.application;

import java.util.UUID;

/**
 * Indicates that an application use case cannot find the requested service request.
 * The exception belongs to the request module because multiple modules may look up this resource.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public class ServiceRequestNotFoundException extends RuntimeException {

    public ServiceRequestNotFoundException(UUID requestId) {
        super("Service request not found: " + requestId);
    }
}
