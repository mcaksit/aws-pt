package com.example.awstraining.request.application;

import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.DraftModificationNotAllowedException;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Verifies version and lifecycle rules in the draft-update application use case.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
class UpdateServiceRequestServiceTest {

    @Test
    void shouldUpdateADraftUsingTheCurrentVersion() {
        ServiceRequestRepository repository = mock(ServiceRequestRepository.class);
        UpdateServiceRequestService service = new UpdateServiceRequestService(repository);
        UUID requestId = UUID.randomUUID();
        ServiceRequest request = newDraft();
        when(repository.findById(requestId)).thenReturn(Optional.of(request));
        when(repository.save(request)).thenReturn(request);

        ServiceRequest updated = service.update(new UpdateServiceRequestCommand(
                requestId, 0, ServiceCategory.HEATING, "The heater stops after five minutes.", "Mesa"));

        assertThat(updated.getCategory()).isEqualTo(ServiceCategory.HEATING);
        assertThat(updated.getDescription()).isEqualTo("The heater stops after five minutes.");
        assertThat(updated.getArea()).isEqualTo("Mesa");
        verify(repository).save(request);
    }

    @Test
    void shouldRejectAStaleClientVersion() {
        ServiceRequestRepository repository = mock(ServiceRequestRepository.class);
        UpdateServiceRequestService service = new UpdateServiceRequestService(repository);
        UUID requestId = UUID.randomUUID();
        when(repository.findById(requestId)).thenReturn(Optional.of(newDraft()));

        assertThatThrownBy(() -> service.update(new UpdateServiceRequestCommand(
                requestId, 4, ServiceCategory.HEATING, "Updated description", "Mesa")))
                .isInstanceOf(StaleServiceRequestVersionException.class)
                .hasMessageContaining("expected 4 but was 0");
    }

    @Test
    void shouldRejectEditingAfterSubmission() {
        ServiceRequestRepository repository = mock(ServiceRequestRepository.class);
        UpdateServiceRequestService service = new UpdateServiceRequestService(repository);
        UUID requestId = UUID.randomUUID();
        ServiceRequest request = newDraft();
        request.submit();
        when(repository.findById(requestId)).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> service.update(new UpdateServiceRequestCommand(
                requestId, 0, ServiceCategory.HEATING, "Updated description", "Mesa")))
                .isInstanceOf(DraftModificationNotAllowedException.class);
    }

    private static ServiceRequest newDraft() {
        return ServiceRequest.draft(
                UUID.randomUUID(), ServiceCategory.PLUMBING, "The kitchen tap is leaking.", "Tempe");
    }
}
