package com.example.awstraining.assignment.infrastructure.availability;

/**
 * Defines the minimum JSON response contract expected from the availability service.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public record AvailabilityResponse(boolean available) {
}
