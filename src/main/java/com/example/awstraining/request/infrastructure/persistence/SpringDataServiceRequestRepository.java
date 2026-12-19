package com.example.awstraining.request.infrastructure.persistence;

import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Internal Spring Data repository used only by the JPA request adapter.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public interface SpringDataServiceRequestRepository extends JpaRepository<ServiceRequest, UUID> {

    /**
     * Uses an interface projection so the discovery query selects only fields safe for the open-work list.
     */
    Page<OpenServiceRequestView> findByStatusAndCategory(
            ServiceRequestStatus status,
            ServiceCategory category,
            Pageable pageable);
}
