package com.example.awstraining.assignment.infrastructure.persistence;

import com.example.awstraining.assignment.application.port.AssignmentRepository;
import com.example.awstraining.assignment.domain.Assignment;
import org.springframework.stereotype.Repository;

/**
 * Adapts the assignment persistence port to Spring Data JPA.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
@Repository
public class JpaAssignmentRepositoryAdapter implements AssignmentRepository {

    private final SpringDataAssignmentRepository repository;

    public JpaAssignmentRepositoryAdapter(SpringDataAssignmentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Assignment save(Assignment assignment) {
        return repository.save(assignment);
    }

    @Override
    public void flush() {
        repository.flush();
    }
}
