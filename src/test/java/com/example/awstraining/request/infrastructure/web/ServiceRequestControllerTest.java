package com.example.awstraining.request.infrastructure.web;

import com.example.awstraining.request.application.CreateServiceRequestService;
import com.example.awstraining.request.application.GetServiceRequestService;
import com.example.awstraining.request.application.ServiceRequestNotFoundException;
import com.example.awstraining.request.application.OpenServiceRequestPage;
import com.example.awstraining.request.application.OpenServiceRequestSummary;
import com.example.awstraining.request.application.SearchOpenServiceRequestsService;
import com.example.awstraining.request.application.StaleServiceRequestVersionException;
import com.example.awstraining.request.application.SubmitServiceRequestService;
import com.example.awstraining.request.application.UpdateServiceRequestService;
import com.example.awstraining.request.domain.DraftModificationNotAllowedException;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.domain.ServiceRequestStatus;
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

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
@Import({GlobalApiExceptionHandler.class, ApiSecurityConfiguration.class, CurrentActorAuthorization.class})
class ServiceRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateServiceRequestService createService;

    @MockitoBean
    private GetServiceRequestService getService;

    @MockitoBean
    private UpdateServiceRequestService updateService;

    @MockitoBean
    private SubmitServiceRequestService submitService;

    @MockitoBean
    private SearchOpenServiceRequestsService searchService;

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

    @Test
    void shouldUpdateADraft() throws Exception {
        UUID requestId = UUID.randomUUID();
        ServiceRequest updated = mockRequest(requestId, UUID.randomUUID());
        when(updated.getCategory()).thenReturn(ServiceCategory.HEATING);
        when(updated.getDescription()).thenReturn("The heater stops after five minutes.");
        when(updateService.update(any())).thenReturn(updated);

        mockMvc.perform(patch("/v1/service-requests/{requestId}", requestId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUpdateBody(0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("HEATING"))
                .andExpect(jsonPath("$.description").value("The heater stops after five minutes."));
    }

    @Test
    void shouldReturnConflictForAStaleVersion() throws Exception {
        UUID requestId = UUID.randomUUID();
        when(updateService.update(any()))
                .thenThrow(new StaleServiceRequestVersionException(requestId, 0, 1));

        mockMvc.perform(patch("/v1/service-requests/{requestId}", requestId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUpdateBody(0)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("STALE_VERSION"));
    }

    @Test
    void shouldReturnUnprocessableEntityAfterDraftState() throws Exception {
        when(updateService.update(any()))
                .thenThrow(new DraftModificationNotAllowedException(ServiceRequestStatus.OPEN));

        mockMvc.perform(patch("/v1/service-requests/{requestId}", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUpdateBody(0)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("INVALID_STATE_TRANSITION"));
    }

    @Test
    void shouldValidateDraftUpdateFields() throws Exception {
        mockMvc.perform(patch("/v1/service-requests/{requestId}", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"version\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void shouldSubmitADraftAsOpenWork() throws Exception {
        UUID requestId = UUID.randomUUID();
        ServiceRequest submitted = mockRequest(requestId, UUID.randomUUID());
        when(submitted.getStatus()).thenReturn(ServiceRequestStatus.OPEN);
        when(submitted.getSubmittedAt()).thenReturn(Instant.parse("2026-12-19T15:00:00Z"));
        when(submitService.submit(requestId)).thenReturn(submitted);

        mockMvc.perform(post("/v1/service-requests/{requestId}/submission", requestId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.submittedAt").value("2026-12-19T15:00:00Z"));
    }

    @Test
    void shouldReturnARedactedPageOfOpenWork() throws Exception {
        UUID requestId = UUID.randomUUID();
        when(searchService.search(ServiceCategory.PLUMBING, 0, 20))
                .thenReturn(new OpenServiceRequestPage(
                        List.of(new OpenServiceRequestSummary(
                                requestId,
                                ServiceCategory.PLUMBING,
                                "North Phoenix",
                                Instant.parse("2026-12-19T16:00:00Z"))),
                        0,
                        20,
                        1,
                        1));

        mockMvc.perform(get("/v1/service-requests")
                        .queryParam("category", "PLUMBING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].requestId").value(requestId.toString()))
                .andExpect(jsonPath("$.items[0].category").value("PLUMBING"))
                .andExpect(jsonPath("$.items[0].area").value("North Phoenix"))
                .andExpect(jsonPath("$.items[0].customerId").doesNotExist())
                .andExpect(jsonPath("$.items[0].description").doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(1));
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

    private static String validUpdateBody(long version) {
        return """
                {
                  "version": %d,
                  "category": "HEATING",
                  "description": "The heater stops after five minutes.",
                  "area": "Mesa"
                }
                """.formatted(version);
    }
}
