package com.example.awstraining.assignment.application;

import com.example.awstraining.assignment.application.port.ProfessionalAvailabilityPort;
import com.example.awstraining.assignment.domain.Assignment;
import org.springframework.stereotype.Service;

/**
 * Coordinates availability checking and the transactional claim operation.
 * The remote-capable check deliberately finishes before the database transaction begins.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
@Service
public class ClaimServiceRequestService {

    private final ProfessionalAvailabilityPort availabilityPort;
    private final ClaimServiceRequestTransaction claimTransaction;

    public ClaimServiceRequestService(
            ProfessionalAvailabilityPort availabilityPort,
            ClaimServiceRequestTransaction claimTransaction) {
        this.availabilityPort = availabilityPort;
        this.claimTransaction = claimTransaction;
    }

    /**
     * Claims an open request for one professional.
     *
     * <p>The availability port may call another service, so it must execute before the
     * transaction bean is invoked. An unavailable professional never reaches persistence.</p>
     */
    public Assignment claim(ClaimServiceRequestCommand command) {
        if (!availabilityPort.isAvailable(command.professionalId())) {
            throw new ProfessionalNotAvailableException(command.professionalId());
        }
        return claimTransaction.claim(command);
    }
}
