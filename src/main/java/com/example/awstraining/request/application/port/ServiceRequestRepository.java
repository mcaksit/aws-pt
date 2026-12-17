package com.example.awstraining.request.application.port;

import com.example.awstraining.request.domain.ServiceRequest;

import java.util.Optional;
import java.util.UUID;

/**
 * Defines the request lookup capability needed by application use cases.
 * Keeping this as a plain Java interface prevents business orchestration from depending on JPA.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public interface ServiceRequestRepository {

    Optional<ServiceRequest> findById(UUID requestId);

    ServiceRequest save(ServiceRequest request);
}
