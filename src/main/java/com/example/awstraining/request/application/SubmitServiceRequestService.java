package com.example.awstraining.request.application;

import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Publishes one draft inside a short local transaction.
 * Submission is separate from generic editing so clients cannot choose arbitrary lifecycle states.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
@Service
public class SubmitServiceRequestService {

    private final ServiceRequestRepository requestRepository;

    public SubmitServiceRequestService(ServiceRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    /**
     * Moves a draft to OPEN and safely returns an already-open request on a repeated call.
     */
    @Transactional
    public ServiceRequest submit(UUID requestId) {
        ServiceRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ServiceRequestNotFoundException(requestId));

        request.submit();
        return requestRepository.save(request);
    }
}
