package com.example.awstraining.assignment.infrastructure.persistence;

import com.example.awstraining.assignment.domain.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Internal Spring Data repository used only by the JPA assignment adapter.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public interface SpringDataAssignmentRepository extends JpaRepository<Assignment, UUID> {
}
