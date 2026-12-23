package com.example.awstraining.assignment.infrastructure.web;

import com.example.awstraining.assignment.application.ClaimServiceRequestService;
import com.example.awstraining.assignment.application.ServiceRequestNotAvailableException;
import com.example.awstraining.assignment.application.ProfessionalNotAvailableException;
import com.example.awstraining.assignment.application.AvailabilityServiceUnavailableException;
import com.example.awstraining.assignment.domain.Assignment;
import com.example.awstraining.request.application.ServiceRequestNotFoundException;
import com.example.awstraining.shared.infrastructure.web.GlobalApiExceptionHandler;
import com.example.awstraining.shared.infrastructure.security.ApiSecurityConfiguration;
import com.example.awstraining.shared.infrastructure.security.CurrentActorAuthorization;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies the claim HTTP contract independently from persistence infrastructure.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
@WebMvcTest(AssignmentController.class)
@Import({GlobalApiExceptionHandler.class, ApiSecurityConfiguration.class, CurrentActorAuthorization.class})
class AssignmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClaimServiceRequestService claimService;

    @Test
    void shouldReturnTheClaimedAssignment() throws Exception {
        UUID requestId = UUID.randomUUID();
        UUID professionalId = UUID.randomUUID();
        Assignment assignment = Assignment.claim(requestId, professionalId);
        when(claimService.claim(any())).thenReturn(assignment);

        mockMvc.perform(post("/v1/service-requests/{requestId}/claim", requestId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"professionalId":"%s"}
                                """.formatted(professionalId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value(requestId.toString()))
                .andExpect(jsonPath("$.professionalId").value(professionalId.toString()))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.claimedAt").isNotEmpty());
    }

    @Test
    void shouldReturnNotFoundForAnUnknownRequest() throws Exception {
        UUID requestId = UUID.randomUUID();
        when(claimService.claim(any())).thenThrow(new ServiceRequestNotFoundException(requestId));

        mockMvc.perform(post("/v1/service-requests/{requestId}/claim", requestId)
                        .header("X-Correlation-ID", "correlation-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isNotFound())
                .andExpect(header().string("X-Correlation-ID", "correlation-123"))
                .andExpect(jsonPath("$.code").value("REQUEST_NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/v1/service-requests/" + requestId + "/claim"))
                .andExpect(jsonPath("$.correlationId").value("correlation-123"));
    }

    @Test
    void shouldReturnConflictWhenTheRequestIsUnavailable() throws Exception {
        UUID requestId = UUID.randomUUID();
        when(claimService.claim(any())).thenThrow(new ServiceRequestNotAvailableException(requestId));

        mockMvc.perform(post("/v1/service-requests/{requestId}/claim", requestId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("REQUEST_ALREADY_CLAIMED"))
                .andExpect(jsonPath("$.correlationId").isNotEmpty());
    }

    @Test
    void shouldReturnConflictWhenTheProfessionalIsUnavailable() throws Exception {
        UUID professionalId = UUID.randomUUID();
        when(claimService.claim(any())).thenThrow(new ProfessionalNotAvailableException(professionalId));

        mockMvc.perform(post("/v1/service-requests/{requestId}/claim", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"professionalId":"%s"}
                                """.formatted(professionalId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PROFESSIONAL_NOT_AVAILABLE"));
    }

    @Test
    void shouldReturnServiceUnavailableWhenAvailabilityCannotBeVerified() throws Exception {
        UUID professionalId = UUID.randomUUID();
        when(claimService.claim(any())).thenThrow(new AvailabilityServiceUnavailableException(
                professionalId,
                new IllegalStateException("provider unavailable")));

        mockMvc.perform(post("/v1/service-requests/{requestId}/claim", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"professionalId":"%s"}
                                """.formatted(professionalId)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("AVAILABILITY_SERVICE_UNAVAILABLE"));
    }

    @Test
    void shouldReturnValidationDetailsWhenProfessionalIdIsMissing() throws Exception {
        mockMvc.perform(post("/v1/service-requests/{requestId}/claim", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations[0].field").value("professionalId"))
                .andExpect(jsonPath("$.violations[0].message").value("professionalId is required"));
    }

    @Test
    void shouldReturnBadRequestForAnInvalidRequestId() throws Exception {
        mockMvc.perform(post("/v1/service-requests/not-a-uuid/claim")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    private static String validBody() {
        return """
                {"professionalId":"%s"}
                """.formatted(UUID.randomUUID());
    }
}
