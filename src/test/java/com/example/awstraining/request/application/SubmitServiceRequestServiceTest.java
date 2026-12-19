package com.example.awstraining.request.application;

import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.domain.ServiceRequestStatus;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Verifies request publication and not-found behavior at the application boundary.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
class SubmitServiceRequestServiceTest {

    @Test
    void shouldPublishADraftAsOpenWork() {
        ServiceRequestRepository repository = mock(ServiceRequestRepository.class);
        SubmitServiceRequestService service = new SubmitServiceRequestService(repository);
        UUID requestId = UUID.randomUUID();
        ServiceRequest request = newDraft();
        when(repository.findById(requestId)).thenReturn(Optional.of(request));
        when(repository.save(request)).thenReturn(request);

        ServiceRequest submitted = service.submit(requestId);

        assertThat(submitted.getStatus()).isEqualTo(ServiceRequestStatus.OPEN);
        assertThat(submitted.getSubmittedAt()).isNotNull();
        verify(repository).save(request);
    }

    @Test
    void shouldFailClearlyWhenTheRequestDoesNotExist() {
        ServiceRequestRepository repository = mock(ServiceRequestRepository.class);
        SubmitServiceRequestService service = new SubmitServiceRequestService(repository);
        UUID requestId = UUID.randomUUID();
        when(repository.findById(requestId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.submit(requestId))
                .isInstanceOf(ServiceRequestNotFoundException.class)
                .hasMessageContaining(requestId.toString());
    }

    private static ServiceRequest newDraft() {
        return ServiceRequest.draft(
                UUID.randomUUID(), ServiceCategory.PLUMBING, "The kitchen tap is leaking.", "Tempe");
    }
}
