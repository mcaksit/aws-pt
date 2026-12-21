package com.example.awstraining.assignment.infrastructure.availability;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Activates the external availability adapter only for production-like HTTP mode.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
@Configuration
@ConditionalOnProperty(name = "availability.client.mode", havingValue = "http")
@EnableConfigurationProperties(AvailabilityClientProperties.class)
public class AvailabilityHttpConfiguration {
}
