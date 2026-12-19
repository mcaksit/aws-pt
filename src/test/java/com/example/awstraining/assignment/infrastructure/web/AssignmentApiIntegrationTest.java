package com.example.awstraining.assignment.infrastructure.web;

import com.example.awstraining.assignment.infrastructure.persistence.SpringDataAssignmentRepository;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.domain.ServiceRequestStatus;
import com.example.awstraining.request.infrastructure.persistence.SpringDataServiceRequestRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies the claim workflow across HTTP, application, transaction, JPA, and the database.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AssignmentApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SpringDataServiceRequestRepository requestRepository;

    @Autowired
    private SpringDataAssignmentRepository assignmentRepository;

    @Test
    void shouldPersistTheCompleteClaimWorkflow() throws Exception {
        ServiceRequest request = ServiceRequest.draft(
                UUID.randomUUID(),
                ServiceCategory.PLUMBING,
                "The kitchen tap is leaking.",
                "Phoenix");
        request.submit();
        request = requestRepository.saveAndFlush(request);
        UUID professionalId = UUID.randomUUID();

        mockMvc.perform(post("/v1/service-requests/{requestId}/claim", request.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"professionalId":"%s"}
                                """.formatted(professionalId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value(request.getId().toString()))
                .andExpect(jsonPath("$.professionalId").value(professionalId.toString()))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        assertThat(requestRepository.findById(request.getId()))
                .get()
                .extracting(ServiceRequest::getStatus)
                .isEqualTo(ServiceRequestStatus.ASSIGNED);
        assertThat(assignmentRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldPublishTheClaimEndpointInOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Home Service Request API"))
                .andExpect(jsonPath("$.paths['/v1/service-requests/{requestId}/claim'].post.summary")
                        .value("Claim an open service request"));
    }
}
