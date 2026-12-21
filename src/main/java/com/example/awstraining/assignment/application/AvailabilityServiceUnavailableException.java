package com.example.awstraining.assignment.application;

import java.util.UUID;

/**
 * Represents a bounded failure of the external professional-availability dependency.
 * The web layer maps it to HTTP 503 without exposing provider-specific details.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public class AvailabilityServiceUnavailableException extends RuntimeException {

    public AvailabilityServiceUnavailableException(UUID professionalId, Throwable cause) {
        super("Professional availability could not be verified for: " + professionalId, cause);
    }
}
