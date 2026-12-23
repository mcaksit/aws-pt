package com.example.awstraining.request.infrastructure.web;

import com.example.awstraining.request.application.CreateServiceRequestCommand;
import com.example.awstraining.request.application.CreateServiceRequestService;
import com.example.awstraining.request.application.GetServiceRequestService;
import com.example.awstraining.request.application.SearchOpenServiceRequestsService;
import com.example.awstraining.request.application.SubmitServiceRequestService;
import com.example.awstraining.request.application.UpdateServiceRequestCommand;
import com.example.awstraining.request.application.UpdateServiceRequestService;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.identity.domain.UserRole;
import com.example.awstraining.shared.infrastructure.security.CurrentActorAuthorization;
import com.example.awstraining.shared.infrastructure.web.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

/**
 * Translates service-request HTTP operations into application use cases.
 * Controllers handle transport concerns only; lifecycle rules stay in the domain model.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
@RestController
@RequestMapping("/v1/service-requests")
@Tag(name = "Service Requests", description = "Customer repair-request lifecycle operations")
@SecurityRequirement(name = "bearerAuth")
public class ServiceRequestController {

    private final CreateServiceRequestService createService;
    private final GetServiceRequestService getService;
    private final UpdateServiceRequestService updateService;
    private final SubmitServiceRequestService submitService;
    private final SearchOpenServiceRequestsService searchService;
    private final CurrentActorAuthorization actorAuthorization;

    public ServiceRequestController(
            CreateServiceRequestService createService,
            GetServiceRequestService getService,
            UpdateServiceRequestService updateService,
            SubmitServiceRequestService submitService,
            SearchOpenServiceRequestsService searchService,
            CurrentActorAuthorization actorAuthorization) {
        this.createService = createService;
        this.getService = getService;
        this.updateService = updateService;
        this.submitService = submitService;
        this.searchService = searchService;
        this.actorAuthorization = actorAuthorization;
    }

    /**
     * Creates a draft and returns its stable URL in the Location response header.
     */
    @Operation(
            summary = "Create a service-request draft",
            description = "Starts an editable draft. It is not visible to professionals until a later submission command.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Draft created successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Request body contains missing or invalid values",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<ServiceRequestResponse> create(
            @Valid @RequestBody CreateServiceRequestRequest request) {
        ServiceRequest created = createService.create(new CreateServiceRequestCommand(
                actorAuthorization.effectiveActorId(request.customerId(), UserRole.CUSTOMER),
                request.category(),
                request.description(),
                request.area()));

        URI location = URI.create("/v1/service-requests/" + created.getId());
        return ResponseEntity.created(location).body(ServiceRequestResponse.from(created));
    }

    /**
     * Returns the current representation of one addressable request resource.
     */
    @Operation(
            summary = "Get a service request",
            description = "Returns one request by its stable identifier when the authenticated customer owns it or is an operations admin.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Service request returned successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Request identifier is malformed",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(
                    responseCode = "404",
                    description = "Service request does not exist",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{requestId}")
    public ResponseEntity<ServiceRequestResponse> get(@PathVariable UUID requestId) {
        ServiceRequest request = getService.get(requestId);
        actorAuthorization.requireCustomerOwnership(request);
        return ResponseEntity.ok(ServiceRequestResponse.from(request));
    }

    /**
     * Updates the editable fields of a private draft using optimistic version checking.
     */
    @Operation(
            summary = "Edit a service-request draft",
            description = "Updates draft fields only. A stale client version is rejected instead of overwriting newer data.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Draft updated successfully"),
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
                    description = "The supplied version is stale",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(
                    responseCode = "422",
                    description = "The request is no longer an editable draft",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping("/{requestId}")
    public ResponseEntity<ServiceRequestResponse> update(
            @PathVariable UUID requestId,
            @Valid @RequestBody UpdateServiceRequestRequest request) {
        actorAuthorization.requireCustomerOwnership(getService.get(requestId));
        ServiceRequest updated = updateService.update(new UpdateServiceRequestCommand(
                requestId,
                request.version(),
                request.category(),
                request.description(),
                request.area()));
        return ResponseEntity.ok(ServiceRequestResponse.from(updated));
    }

    /**
     * Publishes a complete draft as open work using a named business command.
     */
    @Operation(
            summary = "Submit a service-request draft",
            description = "Moves a draft to OPEN so professionals can discover it. Repeating an already successful submission is safe.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Request is open for discovery"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Request identifier is malformed",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(
                    responseCode = "404",
                    description = "Service request does not exist",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(
                    responseCode = "422",
                    description = "Current lifecycle state cannot be submitted",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/{requestId}/submission")
    public ResponseEntity<ServiceRequestResponse> submit(@PathVariable UUID requestId) {
        actorAuthorization.requireCustomerOwnership(getService.get(requestId));
        return ResponseEntity.ok(ServiceRequestResponse.from(submitService.submit(requestId)));
    }

    /**
     * Lists bounded, redacted summaries of open work for one professional category.
     */
    @Operation(
            summary = "Search open service requests",
            description = "Returns only OPEN requests for one category using stable sorting and bounded pagination.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Open requests returned successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Category or pagination values are invalid",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<OpenServiceRequestPageResponse> searchOpen(
            @RequestParam com.example.awstraining.request.domain.ServiceCategory category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(OpenServiceRequestPageResponse.from(
                searchService.search(category, page, size)));
    }
}
