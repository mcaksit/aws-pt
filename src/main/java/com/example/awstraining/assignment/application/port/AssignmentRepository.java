package com.example.awstraining.assignment.application.port;

import com.example.awstraining.assignment.domain.Assignment;

/**
 * Defines the persistence capabilities required by assignment use cases.
 * The application depends on this port without knowing whether JPA or another adapter implements it.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public interface AssignmentRepository {

    Assignment save(Assignment assignment);

    /** Forces pending writes so database concurrency rules fail inside the current use case. */
    void flush();
}
