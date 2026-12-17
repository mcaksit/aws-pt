package com.example.awstraining.identity.domain;

/**
 * Defines the business roles supported by the first version of the platform.
 * Authentication credentials are intentionally managed outside this domain model.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public enum UserRole {

    /** A resident who creates and follows home-service requests. */
    CUSTOMER,

    /** A qualified worker who discovers, claims, schedules, and completes requests. */
    SERVICE_PROFESSIONAL,

    /** A restricted support role that investigates and recovers operational problems. */
    OPERATIONS_ADMIN
}
