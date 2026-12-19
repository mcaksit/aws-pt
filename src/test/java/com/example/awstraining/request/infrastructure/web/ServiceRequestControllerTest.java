package com.example.awstraining.request.infrastructure.web;

import com.example.awstraining.request.application.CreateServiceRequestService;
import com.example.awstraining.request.application.GetServiceRequestService;
import com.example.awstraining.request.application.ServiceRequestNotFoundException;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.domain.ServiceRequestStatus;
import com.example.awstraining.shared.infrastructure.web.GlobalApiExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies the draft-creation HTTP contract without loading persistence infrastructure.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
@WebMvcTest(ServiceRequestController.class)
@Import(GlobalApiExceptionHandler.class)
class ServiceRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateServiceRequestService createService;

    @MockitoBean
    private GetServiceRequestService getService;

    @Test
    void shouldCreateADraftAndReturnItsLocation() throws Exception {
        UUID requestId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        ServiceRequest created = mock(ServiceRequest.class);
        when(created.getId()).thenReturn(requestId);
        when(created.getCustomerId()).thenReturn(customerId);
        when(created.getCategory()).thenReturn(ServiceCategory.PLUMBING);
        when(created.getDescription()).thenReturn("The kitchen tap is leaking.");
        when(created.getArea()).thenReturn("North Phoenix");
        when(created.getStatus()).thenReturn(ServiceRequestStatus.DRAFT);
        when(created.getCreatedAt()).thenReturn(Instant.parse("2026-12-18T12:00:00Z"));
        when(created.getUpdatedAt()).thenReturn(Instant.parse("2026-12-18T12:00:00Z"));
        when(createService.create(any())).thenReturn(created);

        mockMvc.perform(post("/v1/service-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody(customerId)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/v1/service-requests/" + requestId))
                .andExpect(jsonPath("$.requestId").value(requestId.toString()))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void shouldReturnValidationDetailsForMissingFields() throws Exception {
        mockMvc.perform(post("/v1/service-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.violations.length()").value(4));
    }

    @Test
    void shouldRejectAnUnknownCategory() throws Exception {
        mockMvc.perform(post("/v1/service-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "%s",
                                  "category": "ROOFING",
                                  "description": "A roof tile is damaged.",
                                  "area": "North Phoenix"
                                }
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void shouldReturnAnExistingRequest() throws Exception {
        UUID requestId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        ServiceRequest request = mockRequest(requestId, customerId);
        when(getService.get(requestId)).thenReturn(request);

        mockMvc.perform(get("/v1/service-requests/{requestId}", requestId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value(requestId.toString()))
                .andExpect(jsonPath("$.customerId").value(customerId.toString()))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void shouldReturnNotFoundForAnUnknownRequest() throws Exception {
        UUID requestId = UUID.randomUUID();
        when(getService.get(requestId)).thenThrow(new ServiceRequestNotFoundException(requestId));

        mockMvc.perform(get("/v1/service-requests/{requestId}", requestId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("REQUEST_NOT_FOUND"));
    }

    @Test
    void shouldReturnBadRequestForAMalformedRequestId() throws Exception {
        mockMvc.perform(get("/v1/service-requests/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    private static String validBody(UUID customerId) {
        return """
                {
                  "customerId": "%s",
                  "category": "PLUMBING",
                  "description": "The kitchen tap is leaking.",
                  "area": "North Phoenix"
                }
                """.formatted(customerId);
    }

    private static ServiceRequest mockRequest(UUID requestId, UUID customerId) {
        ServiceRequest request = mock(ServiceRequest.class);
        when(request.getId()).thenReturn(requestId);
        when(request.getCustomerId()).thenReturn(customerId);
        when(request.getCategory()).thenReturn(ServiceCategory.PLUMBING);
        when(request.getDescription()).thenReturn("The kitchen tap is leaking.");
        when(request.getArea()).thenReturn("North Phoenix");
        when(request.getStatus()).thenReturn(ServiceRequestStatus.DRAFT);
        when(request.getCreatedAt()).thenReturn(Instant.parse("2026-12-19T12:00:00Z"));
        when(request.getUpdatedAt()).thenReturn(Instant.parse("2026-12-19T12:00:00Z"));
        return request;
    }
}
