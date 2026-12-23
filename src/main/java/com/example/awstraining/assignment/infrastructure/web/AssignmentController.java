package com.example.awstraining.assignment.infrastructure.web;

import com.example.awstraining.assignment.application.ClaimServiceRequestCommand;
import com.example.awstraining.assignment.application.ClaimServiceRequestService;
import com.example.awstraining.assignment.domain.Assignment;
import com.example.awstraining.identity.domain.UserRole;
import com.example.awstraining.shared.infrastructure.security.CurrentActorAuthorization;
import com.example.awstraining.shared.infrastructure.web.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Assignments", description = "Concurrency-safe service-request ownership commands")
@SecurityRequirement(name = "bearerAuth")
public class AssignmentController {

    private final ClaimServiceRequestService claimService;
    private final CurrentActorAuthorization actorAuthorization;

    public AssignmentController(
            ClaimServiceRequestService claimService,
            CurrentActorAuthorization actorAuthorization) {
        this.claimService = claimService;
        this.actorAuthorization = actorAuthorization;
    }

    /**
     * Claims one open request for a professional.
     * A named command endpoint makes the concurrency-sensitive business intent explicit.
     */
    @Operation(
            summary = "Claim an open service request",
            description = "Assigns one professional to an open request. Concurrent attempts produce one success and one conflict.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Request claimed successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Request body or identifier is invalid",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(
                    responseCode = "404",
                    description = "Service request does not exist",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(
                    responseCode = "409",
                    description = "Service request is not available to claim",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(
                    responseCode = "503",
                    description = "Professional availability service is temporarily unavailable",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/{requestId}/claim")
    public ResponseEntity<AssignmentResponse> claim(
            @Parameter(description = "Service-request identifier", required = true)
            @PathVariable UUID requestId,
            @Valid @RequestBody ClaimServiceRequestRequest request) {
        Assignment assignment = claimService.claim(
                new ClaimServiceRequestCommand(
                        requestId,
                        actorAuthorization.effectiveActorId(
                                request.professionalId(), UserRole.SERVICE_PROFESSIONAL)));

        return ResponseEntity.ok(AssignmentResponse.from(assignment));
    }
}
