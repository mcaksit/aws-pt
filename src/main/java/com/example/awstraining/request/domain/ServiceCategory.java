package com.example.awstraining.request.domain;

/**
 * Groups requests into familiar home-service categories without specialist terminology.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public enum ServiceCategory {

    /** Water-related work, such as a leaking tap, pipe, or drain. */
    PLUMBING,

    /** Heating-system work, such as a broken heater or radiator problem. */
    HEATING,

    /** Electrical work, such as a faulty socket, switch, or light circuit. */
    ELECTRICAL,

    /** Repair of a household appliance, such as a dishwasher or washing machine. */
    APPLIANCE,

    /** A valid request that does not yet fit one of the initial specific categories. */
    OTHER
}
