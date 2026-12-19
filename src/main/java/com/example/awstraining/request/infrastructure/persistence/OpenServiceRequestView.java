package com.example.awstraining.request.infrastructure.persistence;

import com.example.awstraining.request.domain.ServiceCategory;

import java.time.Instant;
import java.util.UUID;

/**
 * Spring Data projection for the redacted open-work query.
 * Only these columns are selected instead of hydrating the complete entity.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public interface OpenServiceRequestView {

    UUID getId();

    ServiceCategory getCategory();

    String getArea();

    Instant getCreatedAt();
}
