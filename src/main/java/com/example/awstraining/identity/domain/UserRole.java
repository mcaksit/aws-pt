package com.example.awstraining.identity.domain;

/**
 * Defines the business roles supported by the first version of the platform.
 * Authentication credentials are intentionally managed outside this domain model.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public enum UserRole {
    CUSTOMER,
    SERVICE_PROFESSIONAL,
    OPERATIONS_ADMIN
}
