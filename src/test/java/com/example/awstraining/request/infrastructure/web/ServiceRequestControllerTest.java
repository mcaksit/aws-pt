package com.example.awstraining.request.infrastructure.web;

import com.example.awstraining.request.application.CreateServiceRequestService;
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
}
