package com.example.awstraining.assignment.application.port;

import java.util.UUID;

/**
 * Defines the application-owned contract for checking professional availability.
 * The claim use case does not know whether the answer comes from a local stub or an HTTP service.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public interface ProfessionalAvailabilityPort {

    boolean isAvailable(UUID professionalId);
}
