package com.example.awstraining.assignment.infrastructure.availability;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.time.Duration;

/**
 * Holds type-safe HTTP boundaries for the professional-availability dependency.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
@ConfigurationProperties(prefix = "availability.client")
public record AvailabilityClientProperties(
        URI baseUrl,
        Duration connectTimeout,
        Duration readTimeout) {
}
