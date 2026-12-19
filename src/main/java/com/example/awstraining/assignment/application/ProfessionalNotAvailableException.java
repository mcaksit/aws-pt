package com.example.awstraining.assignment.application;

import java.util.UUID;

/**
 * Indicates that a professional cannot accept another request at the time of the claim.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public class ProfessionalNotAvailableException extends IllegalStateException {

    public ProfessionalNotAvailableException(UUID professionalId) {
        super("Professional is not currently available: " + professionalId);
    }
}
