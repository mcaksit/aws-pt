package com.example.awstraining.assignment.application;

import com.example.awstraining.assignment.application.port.AssignmentRepository;
import com.example.awstraining.assignment.domain.Assignment;
import com.example.awstraining.request.application.ServiceRequestNotFoundException;
import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.domain.ServiceRequestStatus;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Verifies the atomic database portion of the claim use case independently from remote checks.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
class ClaimServiceRequestTransactionTest {

    @Test
    void shouldPersistRequestAndAssignmentTogether() {
        ServiceRequestRepository requestRepository = mock(ServiceRequestRepository.class);
        AssignmentRepository assignmentRepository = mock(AssignmentRepository.class);
        ClaimServiceRequestTransaction transaction =
                new ClaimServiceRequestTransaction(requestRepository, assignmentRepository);
        ClaimServiceRequestCommand command = command();
        ServiceRequest request = openRequest();
        when(requestRepository.findById(command.requestId())).thenReturn(Optional.of(request));
        when(requestRepository.save(request)).thenReturn(request);
        when(assignmentRepository.save(any(Assignment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Assignment result = transaction.claim(command);

        assertThat(request.getStatus()).isEqualTo(ServiceRequestStatus.ASSIGNED);
        assertThat(result.getProfessionalId()).isEqualTo(command.professionalId());
        verify(requestRepository).save(request);
        verify(assignmentRepository).flush();
    }

    @Test
    void shouldRejectAnUnknownRequest() {
        ServiceRequestRepository requestRepository = mock(ServiceRequestRepository.class);
        ClaimServiceRequestTransaction transaction = new ClaimServiceRequestTransaction(
                requestRepository, mock(AssignmentRepository.class));
        ClaimServiceRequestCommand command = command();
        when(requestRepository.findById(command.requestId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transaction.claim(command))
                .isInstanceOf(ServiceRequestNotFoundException.class);
    }

    @Test
    void shouldRejectARequestThatIsNotOpen() {
        ServiceRequestRepository requestRepository = mock(ServiceRequestRepository.class);
        ClaimServiceRequestTransaction transaction = new ClaimServiceRequestTransaction(
                requestRepository, mock(AssignmentRepository.class));
        ClaimServiceRequestCommand command = command();
        when(requestRepository.findById(command.requestId())).thenReturn(Optional.of(ServiceRequest.draft(
                UUID.randomUUID(), ServiceCategory.HEATING, "The heater is cold.", "Mesa")));

        assertThatThrownBy(() -> transaction.claim(command))
                .isInstanceOf(ServiceRequestNotAvailableException.class)
                .hasMessageContaining("current status is DRAFT");
    }

    @Test
    void shouldTranslateAConcurrentDatabaseConflict() {
        ServiceRequestRepository requestRepository = mock(ServiceRequestRepository.class);
        AssignmentRepository assignmentRepository = mock(AssignmentRepository.class);
        ClaimServiceRequestTransaction transaction =
                new ClaimServiceRequestTransaction(requestRepository, assignmentRepository);
        ClaimServiceRequestCommand command = command();
        ServiceRequest request = openRequest();
        when(requestRepository.findById(command.requestId())).thenReturn(Optional.of(request));
        when(requestRepository.save(request)).thenReturn(request);
        when(assignmentRepository.save(any(Assignment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        doThrow(new DataIntegrityViolationException("active request must be unique"))
                .when(assignmentRepository).flush();

        assertThatThrownBy(() -> transaction.claim(command))
                .isInstanceOf(ServiceRequestNotAvailableException.class)
                .hasMessageContaining("was claimed by another professional");
    }

    private static ClaimServiceRequestCommand command() {
        return new ClaimServiceRequestCommand(UUID.randomUUID(), UUID.randomUUID());
    }

    private static ServiceRequest openRequest() {
        ServiceRequest request = ServiceRequest.draft(
                UUID.randomUUID(), ServiceCategory.PLUMBING, "The kitchen tap is leaking.", "Phoenix");
        request.submit();
        return request;
    }
}
