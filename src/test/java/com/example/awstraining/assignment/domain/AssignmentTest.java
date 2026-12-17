package com.example.awstraining.assignment.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifies assignment ownership behavior without database or HTTP dependencies.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
class AssignmentTest {

    @Test
    void shouldCreateAnActiveAssignment() {
        UUID requestId = UUID.randomUUID();
        UUID professionalId = UUID.randomUUID();

        Assignment assignment = Assignment.claim(requestId, professionalId);

        assertThat(assignment.getRequestId()).isEqualTo(requestId);
        assertThat(assignment.getProfessionalId()).isEqualTo(professionalId);
        assertThat(assignment.getStatus()).isEqualTo(AssignmentStatus.ACTIVE);
        assertThat(assignment.isActive()).isTrue();
        assertThat(assignment.getClaimedAt()).isNotNull();
    }

    @Test
    void shouldReleaseAnActiveAssignment() {
        Assignment assignment = newAssignment();

        assignment.release();

        assertThat(assignment.getStatus()).isEqualTo(AssignmentStatus.RELEASED);
        assertThat(assignment.isActive()).isFalse();
        assertThat(assignment.getReleasedAt()).isNotNull();
    }

    @Test
    void shouldRejectReleasingTheSameAssignmentTwice() {
        Assignment assignment = newAssignment();
        assignment.release();

        assertThatThrownBy(assignment::release)
                .isInstanceOf(AssignmentAlreadyReleasedException.class)
                .hasMessage("Assignment has already been released");
    }

    private static Assignment newAssignment() {
        return Assignment.claim(UUID.randomUUID(), UUID.randomUUID());
    }
}
