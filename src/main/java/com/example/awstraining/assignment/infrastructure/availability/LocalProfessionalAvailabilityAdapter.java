package com.example.awstraining.assignment.infrastructure.availability;

import com.example.awstraining.assignment.application.port.ProfessionalAvailabilityPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Keeps local development self-contained until HTTP integration mode is explicitly enabled.
 * It is a replaceable adapter behind the same port used by the external availability service.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
@Component
@ConditionalOnProperty(
        name = "availability.client.mode",
        havingValue = "local",
        matchIfMissing = true)
public class LocalProfessionalAvailabilityAdapter implements ProfessionalAvailabilityPort {

    @Override
    public boolean isAvailable(UUID professionalId) {
        return true;
    }
}
