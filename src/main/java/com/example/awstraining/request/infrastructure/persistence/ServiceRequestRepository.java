package com.example.awstraining.request.infrastructure.persistence;

import com.example.awstraining.request.domain.ServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Provides database access for the service-request aggregate.
 * Business transitions remain on the aggregate instead of being implemented as repository updates.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, UUID> {
}
