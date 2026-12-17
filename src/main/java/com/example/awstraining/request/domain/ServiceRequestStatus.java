package com.example.awstraining.request.domain;

/**
 * Represents the controlled lifecycle of a home-service request.
 * Explicit states prevent arbitrary status strings and invalid workflow transitions.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public enum ServiceRequestStatus {

    /** The customer is still preparing the request; professionals cannot see it. */
    DRAFT,

    /** The request is published and can be discovered and claimed. */
    OPEN,

    /** One service professional has successfully claimed responsibility for the work. */
    ASSIGNED,

    /** Both parties have an agreed appointment for the work. */
    SCHEDULED,

    /** The professional has started the work. */
    IN_PROGRESS,

    /** The work has finished successfully and the request is terminal. */
    COMPLETED,

    /** The request was stopped according to the cancellation rules and is terminal. */
    CANCELLED
}
