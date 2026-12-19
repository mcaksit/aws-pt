package com.example.awstraining.request.infrastructure.web;

import com.example.awstraining.request.application.CreateServiceRequestCommand;
import com.example.awstraining.request.application.CreateServiceRequestService;
import com.example.awstraining.request.domain.ServiceRequest;
import com.example.awstraining.shared.infrastructure.web.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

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
public class ServiceRequestController {

    private final CreateServiceRequestService createService;

    public ServiceRequestController(CreateServiceRequestService createService) {
        this.createService = createService;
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
                request.customerId(),
                request.category(),
                request.description(),
                request.area()));

        URI location = URI.create("/v1/service-requests/" + created.getId());
        return ResponseEntity.created(location).body(ServiceRequestResponse.from(created));
    }
}
