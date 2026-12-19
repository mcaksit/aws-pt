package com.example.awstraining.request.application;

import com.example.awstraining.request.application.port.ServiceRequestRepository;
import com.example.awstraining.request.domain.ServiceCategory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * Coordinates the professional discovery query without exposing persistence entities.
 * Page bounds protect database and application resources from unbounded list requests.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
@Service
public class SearchOpenServiceRequestsService {

    public static final int MAX_PAGE_SIZE = 50;

    private final ServiceRequestRepository requestRepository;

    public SearchOpenServiceRequestsService(ServiceRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    /**
     * Finds one stable page of open requests for the requested service category.
     */
    @Transactional(readOnly = true)
    public OpenServiceRequestPage search(ServiceCategory category, int page, int size) {
        Objects.requireNonNull(category, "category must not be null");
        if (page < 0) {
            throw new InvalidSearchCriteriaException("page must be zero or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidSearchCriteriaException(
                    "size must be between 1 and " + MAX_PAGE_SIZE);
        }
        return requestRepository.findOpenByCategory(category, page, size);
    }
}
