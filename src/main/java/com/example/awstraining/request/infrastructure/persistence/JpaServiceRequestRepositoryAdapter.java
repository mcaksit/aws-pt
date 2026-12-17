package com.example.awstraining.request.infrastructure.persistence;

import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceRequest;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Adapts the request persistence port to Spring Data JPA.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
@Repository
public class JpaServiceRequestRepositoryAdapter implements ServiceRequestRepository {

    private final SpringDataServiceRequestRepository repository;

    public JpaServiceRequestRepositoryAdapter(SpringDataServiceRequestRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ServiceRequest> findById(UUID requestId) {
        return repository.findById(requestId);
    }

    @Override
    public ServiceRequest save(ServiceRequest request) {
        return repository.save(request);
    }
}
