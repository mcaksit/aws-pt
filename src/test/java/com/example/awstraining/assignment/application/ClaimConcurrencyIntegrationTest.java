package com.example.awstraining.assignment.application;

import com.example.awstraining.assignment.domain.Assignment;
import com.example.awstraining.assignment.infrastructure.persistence.SpringDataAssignmentRepository;
import com.example.awstraining.request.domain.ServiceCategory;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.request.domain.ServiceRequestStatus;
import com.example.awstraining.request.infrastructure.persistence.SpringDataServiceRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Proves the one-winner claim invariant with simultaneous threads and real transactions.
 *
 * @author Mehmet Aksit
 * @since 2026-12-21
 */
@SpringBootTest
class ClaimConcurrencyIntegrationTest {

    @Autowired
    private ClaimServiceRequestService claimService;

    @Autowired
    private SpringDataServiceRequestRepository requestRepository;

    @Autowired
    private SpringDataAssignmentRepository assignmentRepository;

    @BeforeEach
    void cleanDatabase() {
        assignmentRepository.deleteAll();
        requestRepository.deleteAll();
    }

    @Test
    void shouldAllowExactlyOneProfessionalToClaimTheSameRequest() throws Exception {
        ServiceRequest request = ServiceRequest.draft(
                UUID.randomUUID(),
                ServiceCategory.PLUMBING,
                "The kitchen tap is leaking.",
                "Phoenix");
        request.submit();
        request = requestRepository.saveAndFlush(request);
        UUID requestId = request.getId();
        UUID firstProfessional = UUID.randomUUID();
        UUID secondProfessional = UUID.randomUUID();

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        List<ClaimAttempt> attempts;
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<ClaimAttempt> first = executor.submit(
                    () -> claimAtTheSameTime(requestId, firstProfessional, ready, start));
            Future<ClaimAttempt> second = executor.submit(
                    () -> claimAtTheSameTime(requestId, secondProfessional, ready, start));

            ready.await();
            start.countDown();
            attempts = List.of(first.get(), second.get());
        }

        List<ClaimAttempt> successes = attempts.stream().filter(ClaimAttempt::successful).toList();
        List<ClaimAttempt> conflicts = attempts.stream().filter(attempt -> !attempt.successful()).toList();

        assertThat(successes).hasSize(1);
        assertThat(conflicts).hasSize(1);
        assertThat(conflicts.getFirst().failure()).isInstanceOf(ServiceRequestNotAvailableException.class);

        List<Assignment> assignments = assignmentRepository.findAll();
        assertThat(assignments).hasSize(1);
        assertThat(assignments.getFirst().getProfessionalId())
                .isEqualTo(successes.getFirst().professionalId());
        assertThat(requestRepository.findById(requestId))
                .get()
                .extracting(ServiceRequest::getStatus)
                .isEqualTo(ServiceRequestStatus.ASSIGNED);
    }

    private ClaimAttempt claimAtTheSameTime(
            UUID requestId,
            UUID professionalId,
            CountDownLatch ready,
            CountDownLatch start) throws InterruptedException {
        ready.countDown();
        start.await();
        try {
            claimService.claim(new ClaimServiceRequestCommand(requestId, professionalId));
            return new ClaimAttempt(professionalId, true, null);
        } catch (RuntimeException exception) {
            return new ClaimAttempt(professionalId, false, exception);
        }
    }

    private record ClaimAttempt(UUID professionalId, boolean successful, RuntimeException failure) {
    }
}
