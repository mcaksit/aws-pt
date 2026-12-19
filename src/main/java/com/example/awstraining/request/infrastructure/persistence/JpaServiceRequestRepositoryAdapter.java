package com.example.awstraining.request.infrastructure.persistence;

import com.example.awstraining.request.application.OpenServiceRequestPage;
import com.example.awstraining.request.application.OpenServiceRequestSummary;
import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.domain.ServiceRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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

    @Override
    public OpenServiceRequestPage findOpenByCategory(ServiceCategory category, int page, int size) {
        // ID is the tie-breaker when requests share the same creation timestamp.
        // This keeps page boundaries stable instead of returning an arbitrary database order.
        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id")));
        Page<OpenServiceRequestView> result = repository.findByStatusAndCategory(
                ServiceRequestStatus.OPEN,
                category,
                pageable);

        return new OpenServiceRequestPage(
                result.getContent().stream()
                        .map(view -> new OpenServiceRequestSummary(
                                view.getId(), view.getCategory(), view.getArea(), view.getCreatedAt()))
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }
}
