package com.example.awstraining.assignment.application;

import com.example.awstraining.request.application.ServiceRequestNotFoundException;
import com.example.awstraining.assignment.application.port.AssignmentRepository;
import com.example.awstraining.assignment.domain.Assignment;
import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.domain.ServiceRequestStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Verifies claim orchestration independently from the web and database adapters.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
@ExtendWith(MockitoExtension.class)
class ClaimServiceRequestServiceTest {

    @Mock
    private ServiceRequestRepository requestRepository;

    @Mock
    private AssignmentRepository assignmentRepository;

    @InjectMocks
    private ClaimServiceRequestService service;

    @Test
    void shouldClaimAnOpenRequest() {
        UUID requestId = UUID.randomUUID();
        UUID professionalId = UUID.randomUUID();
        ServiceRequest request = openRequest();
        when(requestRepository.findById(requestId)).thenReturn(Optional.of(request));
        when(requestRepository.save(request)).thenReturn(request);
        when(assignmentRepository.save(any(Assignment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Assignment result = service.claim(new ClaimServiceRequestCommand(requestId, professionalId));

        assertThat(request.getStatus()).isEqualTo(ServiceRequestStatus.ASSIGNED);
        assertThat(result.getRequestId()).isEqualTo(requestId);
        assertThat(result.getProfessionalId()).isEqualTo(professionalId);

        ArgumentCaptor<Assignment> assignmentCaptor = ArgumentCaptor.forClass(Assignment.class);
        verify(requestRepository).save(request);
        verify(assignmentRepository).save(assignmentCaptor.capture());
        verify(assignmentRepository).flush();
        assertThat(assignmentCaptor.getValue().isActive()).isTrue();
    }

    @Test
    void shouldRejectAnUnknownRequest() {
        UUID requestId = UUID.randomUUID();
        when(requestRepository.findById(requestId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.claim(commandFor(requestId)))
                .isInstanceOf(ServiceRequestNotFoundException.class)
                .hasMessage("Service request not found: " + requestId);
    }

    @Test
    void shouldRejectARequestThatIsNotOpen() {
        UUID requestId = UUID.randomUUID();
        ServiceRequest draft = ServiceRequest.draft(
                UUID.randomUUID(), ServiceCategory.HEATING, "The heater is cold.", "Mesa");
        when(requestRepository.findById(requestId)).thenReturn(Optional.of(draft));

        assertThatThrownBy(() -> service.claim(commandFor(requestId)))
                .isInstanceOf(ServiceRequestNotAvailableException.class)
                .hasMessage("Service request " + requestId + " is not available; current status is DRAFT");
    }

    @Test
    void shouldReportAConcurrentClaimAsUnavailable() {
        UUID requestId = UUID.randomUUID();
        ServiceRequest request = openRequest();
        when(requestRepository.findById(requestId)).thenReturn(Optional.of(request));
        when(requestRepository.save(request)).thenReturn(request);
        when(assignmentRepository.save(any(Assignment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        doThrow(new DataIntegrityViolationException("active request must be unique"))
                .when(assignmentRepository).flush();

        assertThatThrownBy(() -> service.claim(commandFor(requestId)))
                .isInstanceOf(ServiceRequestNotAvailableException.class)
                .hasMessage("Service request " + requestId + " was claimed by another professional");
    }

    private static ClaimServiceRequestCommand commandFor(UUID requestId) {
        return new ClaimServiceRequestCommand(requestId, UUID.randomUUID());
    }

    private static ServiceRequest openRequest() {
        ServiceRequest request = ServiceRequest.draft(
                UUID.randomUUID(), ServiceCategory.PLUMBING, "The kitchen tap is leaking.", "Phoenix");
        request.submit();
        return request;
    }
}
