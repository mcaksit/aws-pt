package com.example.awstraining.assignment.infrastructure.availability;

import com.example.awstraining.assignment.application.AvailabilityServiceUnavailableException;
import com.example.awstraining.assignment.application.port.ProfessionalAvailabilityPort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Objects;
import java.util.UUID;

/**
 * Calls the professional-availability service through a bounded synchronous HTTP adapter.
 * Retry and circuit breaker apply only to this idempotent read, never to the claim transaction.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
@Component
@ConditionalOnProperty(name = "availability.client.mode", havingValue = "http")
public class HttpProfessionalAvailabilityAdapter implements ProfessionalAvailabilityPort {

    static final String RESILIENCE_INSTANCE = "professionalAvailability";

    private final RestClient restClient;

    public HttpProfessionalAvailabilityAdapter(AvailabilityClientProperties properties) {
        Objects.requireNonNull(properties.baseUrl(), "availability.client.base-url must be configured");
        Objects.requireNonNull(properties.connectTimeout(), "availability.client.connect-timeout must be configured");
        Objects.requireNonNull(properties.readTimeout(), "availability.client.read-timeout must be configured");

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.connectTimeout());
        requestFactory.setReadTimeout(properties.readTimeout());
        this.restClient = RestClient.builder()
                .baseUrl(properties.baseUrl().toString())
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    @Retry(name = RESILIENCE_INSTANCE)
    @CircuitBreaker(name = RESILIENCE_INSTANCE, fallbackMethod = "unavailableFallback")
    public boolean isAvailable(UUID professionalId) {
        AvailabilityResponse response = restClient.get()
                .uri("/v1/professionals/{professionalId}/availability", professionalId)
                .retrieve()
                .body(AvailabilityResponse.class);
        if (response == null) {
            throw new AvailabilityServiceUnavailableException(
                    professionalId,
                    new IllegalStateException("Availability service returned an empty response"));
        }
        return response.available();
    }

    /**
     * Normalizes timeouts, provider errors, and open-circuit rejections into one safe application failure.
     */
    private boolean unavailableFallback(UUID professionalId, Throwable cause) {
        if (cause instanceof AvailabilityServiceUnavailableException unavailable) {
            throw unavailable;
        }
        throw new AvailabilityServiceUnavailableException(professionalId, cause);
    }
}
