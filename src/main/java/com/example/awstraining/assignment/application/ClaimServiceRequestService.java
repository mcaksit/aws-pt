package com.example.awstraining.assignment.application;

import com.example.awstraining.assignment.application.port.AssignmentRepository;
import com.example.awstraining.assignment.domain.Assignment;
import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.application.ServiceRequestNotFoundException;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.domain.ServiceRequestStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Coordinates the complete claim use case inside one local database transaction.
 * The request status and assignment record either succeed together or roll back together.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
@Service
public class ClaimServiceRequestService {

    private final ServiceRequestRepository requestRepository;
    private final AssignmentRepository assignmentRepository;

    public ClaimServiceRequestService(
            ServiceRequestRepository requestRepository,
            AssignmentRepository assignmentRepository) {
        this.requestRepository = requestRepository;
        this.assignmentRepository = assignmentRepository;
    }

    /**
     * Claims an open request for one professional.
     *
     * <p>The database uniqueness rule and optimistic version are the final safeguards when
     * two professionals act at the same time. A later REST adapter can map the resulting
     * availability exception to HTTP 409 Conflict.</p>
     */
    @Transactional
    public Assignment claim(ClaimServiceRequestCommand command) {
        ServiceRequest request = requestRepository.findById(command.requestId())
                .orElseThrow(() -> new ServiceRequestNotFoundException(command.requestId()));

        if (request.getStatus() != ServiceRequestStatus.OPEN) {
            throw new ServiceRequestNotAvailableException(command.requestId(), request.getStatus());
        }

        request.markAssigned();
        Assignment assignment = Assignment.claim(command.requestId(), command.professionalId());

        try {
            // Flush now so a concurrency conflict is reported by this use case, not at an unknown later point.
            requestRepository.save(request);
            Assignment savedAssignment = assignmentRepository.save(assignment);
            assignmentRepository.flush();
            return savedAssignment;
        } catch (DataIntegrityViolationException | ObjectOptimisticLockingFailureException exception) {
            throw new ServiceRequestNotAvailableException(command.requestId());
        }
    }
}
