package com.example.awstraining.request.application;

import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates a customer-owned draft inside one local database transaction.
 * Submission remains a separate use case because publishing has different rules and side effects.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
@Service
public class CreateServiceRequestService {

    private final ServiceRequestRepository requestRepository;

    public CreateServiceRequestService(ServiceRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    /**
     * Starts an editable draft without making it visible to service professionals.
     */
    @Transactional
    public ServiceRequest create(CreateServiceRequestCommand command) {
        ServiceRequest draft = ServiceRequest.draft(
                command.customerId(),
                command.category(),
                command.description(),
                command.area());
        return requestRepository.save(draft);
    }
}
