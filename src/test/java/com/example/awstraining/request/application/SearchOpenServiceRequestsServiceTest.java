package com.example.awstraining.request.application;

import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceCategory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Verifies bounded pagination before the discovery query reaches persistence.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
class SearchOpenServiceRequestsServiceTest {

    @Test
    void shouldDelegateAValidBoundedSearch() {
        ServiceRequestRepository repository = mock(ServiceRequestRepository.class);
        SearchOpenServiceRequestsService service = new SearchOpenServiceRequestsService(repository);
        OpenServiceRequestPage expected = new OpenServiceRequestPage(List.of(), 0, 20, 0, 0);
        when(repository.findOpenByCategory(ServiceCategory.PLUMBING, 0, 20)).thenReturn(expected);

        OpenServiceRequestPage actual = service.search(ServiceCategory.PLUMBING, 0, 20);

        assertThat(actual).isSameAs(expected);
        verify(repository).findOpenByCategory(ServiceCategory.PLUMBING, 0, 20);
    }

    @Test
    void shouldRejectANegativePage() {
        SearchOpenServiceRequestsService service =
                new SearchOpenServiceRequestsService(mock(ServiceRequestRepository.class));

        assertThatThrownBy(() -> service.search(ServiceCategory.PLUMBING, -1, 20))
                .isInstanceOf(InvalidSearchCriteriaException.class)
                .hasMessage("page must be zero or greater");
    }

    @Test
    void shouldRejectAPageLargerThanTheSafeLimit() {
        SearchOpenServiceRequestsService service =
                new SearchOpenServiceRequestsService(mock(ServiceRequestRepository.class));

        assertThatThrownBy(() -> service.search(ServiceCategory.PLUMBING, 0, 51))
                .isInstanceOf(InvalidSearchCriteriaException.class)
                .hasMessage("size must be between 1 and 50");
    }
}
