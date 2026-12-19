package com.example.awstraining.shared.infrastructure.web;

/**
 * Describes one safe, client-correctable request validation problem.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
public record FieldViolation(String field, String message) {
}
