package com.example.awstraining.assignment.infrastructure.persistence;

import com.example.awstraining.assignment.domain.Assignment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifies that the database, not only Java code, rejects two active owners for one request.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
@DataJpaTest
class AssignmentRepositoryTest {

    @Autowired
    private SpringDataAssignmentRepository repository;

    @Test
    void shouldRejectTwoActiveAssignmentsForTheSameRequest() {
        UUID requestId = UUID.randomUUID();
        repository.saveAndFlush(Assignment.claim(requestId, UUID.randomUUID()));

        Assignment competingAssignment = Assignment.claim(requestId, UUID.randomUUID());

        assertThatThrownBy(() -> repository.saveAndFlush(competingAssignment))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
