package com.example.awstraining.assignment.infrastructure.persistence;

import com.example.awstraining.assignment.domain.Assignment;
import com.example.awstraining.assignment.domain.AssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Provides persistence operations required by assignment use cases.
 * Spring Data supplies the implementation while the assignment module owns the interface.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public interface AssignmentRepository extends JpaRepository<Assignment, UUID> {

    /** Finds the current or historical assignment matching the requested status. */
    Optional<Assignment> findByRequestIdAndStatus(UUID requestId, AssignmentStatus status);
}
