package com.example.awstraining.request.infrastructure.persistence;

import com.example.awstraining.request.application.OpenServiceRequestPage;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies filtering, projection, and pagination against the real JPA mapping.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
@DataJpaTest
class ServiceRequestSearchRepositoryTest {

    @Autowired
    private SpringDataServiceRequestRepository springDataRepository;

    @Test
    void shouldReturnOnlyOpenRequestsFromTheRequestedCategory() {
        ServiceRequest firstOpen = openRequest(ServiceCategory.PLUMBING, "Tempe");
        ServiceRequest secondOpen = openRequest(ServiceCategory.PLUMBING, "Mesa");
        springDataRepository.save(firstOpen);
        springDataRepository.save(secondOpen);
        springDataRepository.save(ServiceRequest.draft(
                UUID.randomUUID(), ServiceCategory.PLUMBING, "Draft plumbing request", "Phoenix"));
        springDataRepository.save(openRequest(ServiceCategory.HEATING, "Scottsdale"));
        springDataRepository.flush();

        JpaServiceRequestRepositoryAdapter adapter =
                new JpaServiceRequestRepositoryAdapter(springDataRepository);
        OpenServiceRequestPage result = adapter.findOpenByCategory(ServiceCategory.PLUMBING, 0, 1);

        assertThat(result.items()).hasSize(1);
        assertThat(result.items().getFirst().category()).isEqualTo(ServiceCategory.PLUMBING);
        assertThat(result.totalElements()).isEqualTo(2);
        assertThat(result.totalPages()).isEqualTo(2);
        assertThat(result.items().getFirst().area()).isIn("Tempe", "Mesa");
    }

    private static ServiceRequest openRequest(ServiceCategory category, String area) {
        ServiceRequest request = ServiceRequest.draft(
                UUID.randomUUID(), category, "A complete request description", area);
        request.submit();
        return request;
    }
}
