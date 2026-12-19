package com.example.awstraining.assignment.infrastructure.web;

import com.example.awstraining.assignment.application.ClaimServiceRequestCommand;
import com.example.awstraining.assignment.application.ClaimServiceRequestService;
import com.example.awstraining.assignment.domain.Assignment;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Translates HTTP claim requests into the assignment application use case.
 * Business and transaction rules remain in the application and domain layers.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
@RestController
@RequestMapping("/v1/service-requests")
public class AssignmentController {

    private final ClaimServiceRequestService claimService;

    public AssignmentController(ClaimServiceRequestService claimService) {
        this.claimService = claimService;
    }

    /**
     * Claims one open request for a professional.
     * A named command endpoint makes the concurrency-sensitive business intent explicit.
     */
    @PostMapping("/{requestId}/claim")
    public ResponseEntity<AssignmentResponse> claim(
            @PathVariable UUID requestId,
            @Valid @RequestBody ClaimServiceRequestRequest request) {
        Assignment assignment = claimService.claim(
                new ClaimServiceRequestCommand(requestId, request.professionalId()));

        return ResponseEntity.ok(AssignmentResponse.from(assignment));
    }
}
