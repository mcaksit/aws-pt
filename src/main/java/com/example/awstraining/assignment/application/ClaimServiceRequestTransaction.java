package com.example.awstraining.assignment.application;

import com.example.awstraining.assignment.application.port.AssignmentRepository;
import com.example.awstraining.assignment.domain.Assignment;
import com.example.awstraining.request.application.ServiceRequestNotFoundException;
import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.domain.ServiceRequestStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Performs only the local, atomic part of claiming a service request.
 * Keeping this in a separate Spring bean ensures the transaction starts after remote checks finish.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
@Service
public class ClaimServiceRequestTransaction {

    private final ServiceRequestRepository requestRepository;
    private final AssignmentRepository assignmentRepository;

    public ClaimServiceRequestTransaction(
            ServiceRequestRepository requestRepository,
            AssignmentRepository assignmentRepository) {
        this.requestRepository = requestRepository;
        this.assignmentRepository = assignmentRepository;
    }

    /**
     * Changes the request and inserts its active assignment in one local transaction.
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
            requestRepository.save(request);
            Assignment savedAssignment = assignmentRepository.save(assignment);
            // Flush now so uniqueness and optimistic-lock failures are translated inside this use case.
            assignmentRepository.flush();
            return savedAssignment;
        } catch (DataIntegrityViolationException | ObjectOptimisticLockingFailureException exception) {
            throw new ServiceRequestNotAvailableException(command.requestId());
        }
    }
}
