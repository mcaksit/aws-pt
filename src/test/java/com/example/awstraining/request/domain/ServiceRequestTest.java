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
    void shouldEditCustomerFieldsWhileRequestIsDraft() {
        ServiceRequest request = newDraft();

        request.editDraft(ServiceCategory.HEATING, "The heater stops after five minutes.", "Mesa");

        assertThat(request.getCategory()).isEqualTo(ServiceCategory.HEATING);
        assertThat(request.getDescription()).isEqualTo("The heater stops after five minutes.");
        assertThat(request.getArea()).isEqualTo("Mesa");
    }

    @Test
    void shouldRejectEditingAfterSubmission() {
        ServiceRequest request = newDraft();
        request.submit();

        assertThatThrownBy(() -> request.editDraft(
                ServiceCategory.HEATING, "Updated description", "Mesa"))
                .isInstanceOf(DraftModificationNotAllowedException.class)
                .hasMessage("Service request cannot be edited while in OPEN status");
    }

    @Test
    void shouldKeepTheOriginalSubmissionWhenAnOpenRequestIsSubmittedAgain() {
        ServiceRequest request = newDraft();
        request.submit();
        var originalSubmittedAt = request.getSubmittedAt();

        request.submit();

        assertThat(request.getStatus()).isEqualTo(ServiceRequestStatus.OPEN);
        assertThat(request.getSubmittedAt()).isEqualTo(originalSubmittedAt);
    }

    @Test
    void shouldCancelAnOpenRequest() {
        ServiceRequest request = newDraft();
        request.submit();

        request.cancel();

        assertThat(request.getStatus()).isEqualTo(ServiceRequestStatus.CANCELLED);
    }

    @Test
    void shouldMoveFromOpenToAssignedAndBackToOpen() {
        ServiceRequest request = newDraft();
        request.submit();

        request.markAssigned();
        assertThat(request.getStatus()).isEqualTo(ServiceRequestStatus.ASSIGNED);

        request.reopenAfterRelease();
        assertThat(request.getStatus()).isEqualTo(ServiceRequestStatus.OPEN);
    }

    @Test
    void shouldRejectAssigningADraftRequest() {
        ServiceRequest request = newDraft();

        assertThatThrownBy(request::markAssigned)
                .isInstanceOf(InvalidRequestTransitionException.class)
                .hasMessage("Cannot move service request from DRAFT to ASSIGNED");
    }

    private static ServiceRequest newDraft() {
        return ServiceRequest.draft(
                UUID.randomUUID(),
                ServiceCategory.ELECTRICAL,
                "A wall socket is not working.",
                "Tempe");
    }
}
