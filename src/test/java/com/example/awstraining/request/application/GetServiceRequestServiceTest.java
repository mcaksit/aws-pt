package com.example.awstraining.request.application;

import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Verifies request lookup rules without HTTP or database infrastructure.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
class GetServiceRequestServiceTest {

    @Test
    void shouldReturnAnExistingRequest() {
        ServiceRequestRepository repository = mock(ServiceRequestRepository.class);
        GetServiceRequestService service = new GetServiceRequestService(repository);
        UUID requestId = UUID.randomUUID();
        ServiceRequest request = ServiceRequest.draft(
                UUID.randomUUID(), ServiceCategory.ELECTRICAL, "A socket is not working.", "Tempe");
        when(repository.findById(requestId)).thenReturn(Optional.of(request));

        assertThat(service.get(requestId)).isSameAs(request);
    }

    @Test
    void shouldRejectAnUnknownRequest() {
        ServiceRequestRepository repository = mock(ServiceRequestRepository.class);
        GetServiceRequestService service = new GetServiceRequestService(repository);
        UUID requestId = UUID.randomUUID();
        when(repository.findById(requestId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(requestId))
                .isInstanceOf(ServiceRequestNotFoundException.class)
                .hasMessageContaining(requestId.toString());
    }
}
