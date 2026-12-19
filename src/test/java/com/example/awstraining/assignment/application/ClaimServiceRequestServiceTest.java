package com.example.awstraining.assignment.application;

import com.example.awstraining.assignment.application.port.ProfessionalAvailabilityPort;
import com.example.awstraining.assignment.domain.Assignment;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Verifies that availability is resolved before the transactional claim operation begins.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
class ClaimServiceRequestServiceTest {

    @Test
    void shouldClaimAfterTheProfessionalIsConfirmedAvailable() {
        ProfessionalAvailabilityPort availabilityPort = mock(ProfessionalAvailabilityPort.class);
        ClaimServiceRequestTransaction transaction = mock(ClaimServiceRequestTransaction.class);
        ClaimServiceRequestService service = new ClaimServiceRequestService(availabilityPort, transaction);
        ClaimServiceRequestCommand command = command();
        Assignment expected = Assignment.claim(command.requestId(), command.professionalId());
        when(availabilityPort.isAvailable(command.professionalId())).thenReturn(true);
        when(transaction.claim(command)).thenReturn(expected);

        Assignment result = service.claim(command);

        assertThat(result).isSameAs(expected);
        verify(availabilityPort).isAvailable(command.professionalId());
        verify(transaction).claim(command);
    }

    @Test
    void shouldRejectAnUnavailableProfessionalBeforePersistence() {
        ProfessionalAvailabilityPort availabilityPort = mock(ProfessionalAvailabilityPort.class);
        ClaimServiceRequestTransaction transaction = mock(ClaimServiceRequestTransaction.class);
        ClaimServiceRequestService service = new ClaimServiceRequestService(availabilityPort, transaction);
        ClaimServiceRequestCommand command = command();
        when(availabilityPort.isAvailable(command.professionalId())).thenReturn(false);

        assertThatThrownBy(() -> service.claim(command))
                .isInstanceOf(ProfessionalNotAvailableException.class)
                .hasMessageContaining(command.professionalId().toString());

        verifyNoInteractions(transaction);
    }

    private static ClaimServiceRequestCommand command() {
        return new ClaimServiceRequestCommand(UUID.randomUUID(), UUID.randomUUID());
    }
}
