package com.example.awstraining.request.application;

import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Coordinates draft editing inside a short local transaction.
 * The explicit client version detects stale forms before they silently overwrite newer data.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
@Service
public class UpdateServiceRequestService {

    private final ServiceRequestRepository requestRepository;

    public UpdateServiceRequestService(ServiceRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    /**
     * Updates only customer-editable fields; lifecycle and ownership remain controlled elsewhere.
     */
    @Transactional
    public ServiceRequest update(UpdateServiceRequestCommand command) {
        ServiceRequest request = requestRepository.findById(command.requestId())
                .orElseThrow(() -> new ServiceRequestNotFoundException(command.requestId()));

        if (request.getVersion() != command.version()) {
            throw new StaleServiceRequestVersionException(
                    command.requestId(), command.version(), request.getVersion());
        }

        request.editDraft(command.category(), command.description(), command.area());
        return requestRepository.save(request);
    }
}
