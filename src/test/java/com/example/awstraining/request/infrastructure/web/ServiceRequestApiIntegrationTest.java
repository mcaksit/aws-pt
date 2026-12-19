package com.example.awstraining.request.infrastructure.web;

import com.example.awstraining.request.domain.ServiceRequestStatus;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.infrastructure.persistence.SpringDataServiceRequestRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercises draft creation through HTTP, application orchestration, JPA, and H2.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
@SpringBootTest
@AutoConfigureMockMvc
class ServiceRequestApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SpringDataServiceRequestRepository repository;

    @Test
    void shouldPersistTheDraftThroughTheCompleteApplicationFlow() throws Exception {
        repository.deleteAll();
        UUID customerId = UUID.randomUUID();

        mockMvc.perform(post("/v1/service-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "%s",
                                  "category": "HEATING",
                                  "description": "The heater stops after a few minutes.",
                                  "area": "Tempe"
                                }
                                """.formatted(customerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(customerId.toString()))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        assertEquals(1, repository.count());
        assertEquals(ServiceRequestStatus.DRAFT, repository.findAll().getFirst().getStatus());
    }

    @Test
    void shouldPublishTheCreateOperationInOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/service-requests'].post.summary")
                        .value("Create a service-request draft"))
                .andExpect(jsonPath("$.paths['/v1/service-requests/{requestId}'].get.summary")
                        .value("Get a service request"))
                .andExpect(jsonPath("$.paths['/v1/service-requests/{requestId}'].patch.summary")
                        .value("Edit a service-request draft"))
                .andExpect(jsonPath("$.paths['/v1/service-requests/{requestId}/submission'].post.summary")
                        .value("Submit a service-request draft"))
                .andExpect(jsonPath("$.paths['/v1/service-requests'].get.summary")
                        .value("Search open service requests"));
    }

    @Test
    void shouldReadAPersistedRequestByItsIdentifier() throws Exception {
        ServiceRequest saved = repository.saveAndFlush(ServiceRequest.draft(
                UUID.randomUUID(),
                ServiceCategory.APPLIANCE,
                "The refrigerator is not cooling.",
                "Scottsdale"));

        mockMvc.perform(get("/v1/service-requests/{requestId}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value(saved.getId().toString()))
                .andExpect(jsonPath("$.category").value("APPLIANCE"))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void shouldPersistAnUpdateAndRejectTheOldVersion() throws Exception {
        ServiceRequest saved = repository.saveAndFlush(ServiceRequest.draft(
                UUID.randomUUID(),
                ServiceCategory.PLUMBING,
                "The kitchen tap is leaking.",
                "Tempe"));

        String updateBody = """
                {
                  "version": 0,
                  "category": "HEATING",
                  "description": "The heater stops after five minutes.",
                  "area": "Mesa"
                }
                """;

        mockMvc.perform(patch("/v1/service-requests/{requestId}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("HEATING"))
                .andExpect(jsonPath("$.version").value(1));

        mockMvc.perform(patch("/v1/service-requests/{requestId}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("STALE_VERSION"));
    }

    @Test
    void shouldSubmitADraftAndKeepRepeatedSubmissionSafe() throws Exception {
        ServiceRequest saved = repository.saveAndFlush(ServiceRequest.draft(
                UUID.randomUUID(),
                ServiceCategory.ELECTRICAL,
                "A wall socket is not working.",
                "Tempe"));

        mockMvc.perform(post("/v1/service-requests/{requestId}/submission", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.submittedAt").isNotEmpty());

        mockMvc.perform(post("/v1/service-requests/{requestId}/submission", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OPEN"));

        assertEquals(ServiceRequestStatus.OPEN, repository.findById(saved.getId()).orElseThrow().getStatus());
    }

    @Test
    void shouldSearchOnlyOpenRequestsInTheRequestedCategory() throws Exception {
        repository.deleteAll();
        ServiceRequest openPlumbing = ServiceRequest.draft(
                UUID.randomUUID(), ServiceCategory.PLUMBING, "The tap is leaking.", "Tempe");
        openPlumbing.submit();
        repository.save(openPlumbing);

        ServiceRequest draftPlumbing = ServiceRequest.draft(
                UUID.randomUUID(), ServiceCategory.PLUMBING, "A pipe is noisy.", "Mesa");
        repository.save(draftPlumbing);

        ServiceRequest openHeating = ServiceRequest.draft(
                UUID.randomUUID(), ServiceCategory.HEATING, "The heater stopped.", "Phoenix");
        openHeating.submit();
        repository.saveAndFlush(openHeating);

        mockMvc.perform(get("/v1/service-requests")
                        .queryParam("category", "PLUMBING")
                        .queryParam("page", "0")
                        .queryParam("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].requestId").value(openPlumbing.getId().toString()))
                .andExpect(jsonPath("$.items[0].category").value("PLUMBING"))
                .andExpect(jsonPath("$.items[0].customerId").doesNotExist())
                .andExpect(jsonPath("$.items[0].description").doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void shouldRejectAnUnboundedSearchPage() throws Exception {
        mockMvc.perform(get("/v1/service-requests")
                        .queryParam("category", "PLUMBING")
                        .queryParam("size", "500"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_SEARCH_CRITERIA"));
    }
}
