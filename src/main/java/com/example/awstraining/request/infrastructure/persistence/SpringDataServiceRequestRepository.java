package com.example.awstraining.request.infrastructure.persistence;

import com.example.awstraining.request.domain.ServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Internal Spring Data repository used only by the JPA request adapter.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public interface SpringDataServiceRequestRepository extends JpaRepository<ServiceRequest, UUID> {
}
