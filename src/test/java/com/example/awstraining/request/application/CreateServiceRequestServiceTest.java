package com.example.awstraining.request.application;

import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.domain.ServiceRequestStatus;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Verifies draft creation independently from HTTP and database infrastructure.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
class CreateServiceRequestServiceTest {

    @Test
    void shouldCreateAndPersistADraft() {
        ServiceRequestRepository repository = mock(ServiceRequestRepository.class);
        when(repository.save(any(ServiceRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        CreateServiceRequestService service = new CreateServiceRequestService(repository);
        UUID customerId = UUID.randomUUID();

        ServiceRequest created = service.create(new CreateServiceRequestCommand(
                customerId,
                ServiceCategory.PLUMBING,
                "The kitchen tap is leaking.",
                "North Phoenix"));

        assertEquals(customerId, created.getCustomerId());
        assertEquals(ServiceCategory.PLUMBING, created.getCategory());
        assertEquals(ServiceRequestStatus.DRAFT, created.getStatus());
        verify(repository).save(created);
    }
}
