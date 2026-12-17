package com.example.awstraining.request.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifies request lifecycle rules independently from HTTP and persistence adapters.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
class ServiceRequestTest {

    @Test
    void shouldCreateARequestAsDraft() {
        UUID customerId = UUID.randomUUID();

        ServiceRequest request = ServiceRequest.draft(
                customerId,
                ServiceCategory.PLUMBING,
                "The kitchen tap is leaking.",
                "North Phoenix");

        assertThat(request.getCustomerId()).isEqualTo(customerId);
        assertThat(request.getStatus()).isEqualTo(ServiceRequestStatus.DRAFT);
        assertThat(request.getDescription()).isEqualTo("The kitchen tap is leaking.");
    }

    @Test
    void shouldOpenARequestWhenSubmitted() {
        ServiceRequest request = newDraft();

        request.submit();

        assertThat(request.getStatus()).isEqualTo(ServiceRequestStatus.OPEN);
        assertThat(request.getSubmittedAt()).isNotNull();
    }

    @Test
    void shouldRejectSubmittingAnOpenRequestAgain() {
        ServiceRequest request = newDraft();
        request.submit();

        assertThatThrownBy(request::submit)
                .isInstanceOf(InvalidRequestTransitionException.class)
                .hasMessage("Cannot move service request from OPEN to OPEN");
    }

    @Test
    void shouldCancelAnOpenRequest() {
        ServiceRequest request = newDraft();
        request.submit();

        request.cancel();

        assertThat(request.getStatus()).isEqualTo(ServiceRequestStatus.CANCELLED);
    }

    private static ServiceRequest newDraft() {
        return ServiceRequest.draft(
                UUID.randomUUID(),
                ServiceCategory.ELECTRICAL,
                "A wall socket is not working.",
                "Tempe");
    }
}
