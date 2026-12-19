package com.example.awstraining.shared.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/**
 * Defines the top-level information displayed by OpenAPI clients and Swagger UI.
 * Endpoint-specific behavior remains documented next to each web adapter.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Home Service Request API",
                version = "v1",
                description = "API for creating, assigning, scheduling, and tracking home-service requests."))
public class OpenApiConfiguration {
}
