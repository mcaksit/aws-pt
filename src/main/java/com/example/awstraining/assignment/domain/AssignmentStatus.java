package com.example.awstraining.assignment.domain;

/**
 * Describes whether a professional currently owns an assignment or has released it.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public enum AssignmentStatus {

    /** The professional currently owns responsibility for the service request. */
    ACTIVE,

    /** The professional returned the request to the open work pool. */
    RELEASED
}
