package com.example.awstraining.shared.infrastructure.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifies JWT role mapping, endpoint rules, and body-identity spoofing protection. */
@SpringBootTest(properties = {
        "app.security.enabled=true",
        "spring.security.oauth2.resourceserver.jwt.issuer-uri=https://identity.example.test",
        "spring.security.oauth2.resourceserver.jwt.audiences=home-service-api"
})
@AutoConfigureMockMvc
class ApiSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void shouldAllowAnonymousLoadBalancerHealthChecks() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void shouldRejectAnonymousApiRequests() throws Exception {
        mockMvc.perform(get("/v1/service-requests")
                        .param("category", "PLUMBING"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAllowACustomerToCreateARequestForTheSameTokenSubject() throws Exception {
        UUID customerId = UUID.randomUUID();
        givenToken("customer-token", customerId, "CUSTOMER");

        mockMvc.perform(post("/v1/service-requests")
                        .header("Authorization", "Bearer customer-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody(customerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(customerId.toString()));
    }

    @Test
    void shouldRejectCustomerIdentitySpoofing() throws Exception {
        UUID authenticatedCustomerId = UUID.randomUUID();
        givenToken("customer-token", authenticatedCustomerId, "CUSTOMER");

        mockMvc.perform(post("/v1/service-requests")
                        .header("Authorization", "Bearer customer-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody(UUID.randomUUID())))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowOnlyTheOwningCustomerToReadARequest() throws Exception {
        UUID ownerId = UUID.randomUUID();
        givenToken("owner-token", ownerId, "CUSTOMER");
        givenToken("other-customer-token", UUID.randomUUID(), "CUSTOMER");

        String createResponse = mockMvc.perform(post("/v1/service-requests")
                        .header("Authorization", "Bearer owner-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody(ownerId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String requestId = objectMapper.readTree(createResponse).get("requestId").asText();

        mockMvc.perform(get("/v1/service-requests/{requestId}", requestId)
                        .header("Authorization", "Bearer owner-token"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v1/service-requests/{requestId}", requestId)
                        .header("Authorization", "Bearer other-customer-token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowProfessionalsButNotCustomersToSearchOpenWork() throws Exception {
        givenToken("professional-token", UUID.randomUUID(), "SERVICE_PROFESSIONAL");
        givenToken("customer-token", UUID.randomUUID(), "CUSTOMER");

        mockMvc.perform(get("/v1/service-requests")
                        .header("Authorization", "Bearer professional-token")
                        .param("category", "PLUMBING"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v1/service-requests")
                        .header("Authorization", "Bearer customer-token")
                        .param("category", "PLUMBING"))
                .andExpect(status().isForbidden());
    }

    private void givenToken(String tokenValue, UUID subject, String role) {
        Jwt jwt = Jwt.withTokenValue(tokenValue)
                .header("alg", "RS256")
                .subject(subject.toString())
                .claim("roles", List.of(role))
                .build();
        when(jwtDecoder.decode(tokenValue)).thenReturn(jwt);
    }

    private String createBody(UUID customerId) {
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
