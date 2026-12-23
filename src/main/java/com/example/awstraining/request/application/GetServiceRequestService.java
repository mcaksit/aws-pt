package com.example.awstraining.request.application;

import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Retrieves one stable service-request resource for the API read model.
 * The web security boundary verifies the current customer's ownership before
 * returning this representation outside the application.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
@Service
public class GetServiceRequestService {

    private final ServiceRequestRepository requestRepository;

    public GetServiceRequestService(ServiceRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    /**
     * Returns one request or a typed application error that the web layer maps to HTTP 404.
     */
    @Transactional(readOnly = true)
    public ServiceRequest get(UUID requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new ServiceRequestNotFoundException(requestId));
    }
}
