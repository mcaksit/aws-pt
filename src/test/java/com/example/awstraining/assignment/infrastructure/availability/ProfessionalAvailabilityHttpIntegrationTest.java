package com.example.awstraining.assignment.infrastructure.availability;

import com.example.awstraining.assignment.application.AvailabilityServiceUnavailableException;
import com.example.awstraining.assignment.application.port.ProfessionalAvailabilityPort;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifies the real HTTP adapter, timeout, bounded retry, and circuit-breaker behavior together.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
@SpringBootTest(properties = {
        "availability.client.mode=http",
        "availability.client.connect-timeout=100ms",
        "availability.client.read-timeout=100ms",
        "resilience4j.retry.instances.professionalAvailability.wait-duration=5ms",
        "resilience4j.circuitbreaker.instances.professionalAvailability.automatic-transition-from-open-to-half-open-enabled=false"
})
class ProfessionalAvailabilityHttpIntegrationTest {

    private static final StubAvailabilityServer STUB = StubAvailabilityServer.start();

    @Autowired
    private ProfessionalAvailabilityPort availabilityPort;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @DynamicPropertySource
    static void registerStubUrl(DynamicPropertyRegistry registry) {
        registry.add("availability.client.base-url", STUB::baseUrl);
    }

    @BeforeEach
    void resetState() {
        STUB.respondWith(Behavior.AVAILABLE);
        circuitBreaker().reset();
    }

    @AfterAll
    static void stopServer() {
        STUB.stop();
    }

    @Test
    void shouldReadAnAvailableResponseThroughTheHttpContract() {
        boolean available = availabilityPort.isAvailable(UUID.randomUUID());

        assertThat(available).isTrue();
        assertThat(STUB.requestCount()).isEqualTo(1);
    }

    @Test
    void shouldRetryTransientFailuresAndThenReturnTheSuccessfulResponse() {
        STUB.respondWith(Behavior.FAIL_TWICE_THEN_AVAILABLE);

        boolean available = availabilityPort.isAvailable(UUID.randomUUID());

        assertThat(available).isTrue();
        assertThat(STUB.requestCount()).isEqualTo(3);
    }

    @Test
    void shouldBoundSlowCallsWithTheReadTimeout() {
        STUB.respondWith(Behavior.SLOW);

        assertThatThrownBy(() -> availabilityPort.isAvailable(UUID.randomUUID()))
                .isInstanceOf(AvailabilityServiceUnavailableException.class);

        assertThat(STUB.requestCount()).isEqualTo(3);
    }

    @Test
    void shouldOpenTheCircuitAndRejectFurtherCallsWithoutContactingTheProvider() {
        STUB.respondWith(Behavior.ALWAYS_FAIL);

        assertThatThrownBy(() -> availabilityPort.isAvailable(UUID.randomUUID()))
                .isInstanceOf(AvailabilityServiceUnavailableException.class);
        assertThatThrownBy(() -> availabilityPort.isAvailable(UUID.randomUUID()))
                .isInstanceOf(AvailabilityServiceUnavailableException.class);

        assertThat(circuitBreaker().getState()).isEqualTo(CircuitBreaker.State.OPEN);
        int callsWhenCircuitOpened = STUB.requestCount();

        assertThatThrownBy(() -> availabilityPort.isAvailable(UUID.randomUUID()))
                .isInstanceOf(AvailabilityServiceUnavailableException.class);
        assertThat(STUB.requestCount()).isEqualTo(callsWhenCircuitOpened);
    }

    private CircuitBreaker circuitBreaker() {
        return circuitBreakerRegistry.circuitBreaker(HttpProfessionalAvailabilityAdapter.RESILIENCE_INSTANCE);
    }

    private enum Behavior {
        AVAILABLE,
        FAIL_TWICE_THEN_AVAILABLE,
        ALWAYS_FAIL,
        SLOW
    }

    /** Small in-process HTTP dependency used only to verify the outbound adapter. */
    private static final class StubAvailabilityServer {

        private final HttpServer server;
        private final ExecutorService executor;
        private final AtomicInteger requests = new AtomicInteger();
        private volatile Behavior behavior = Behavior.AVAILABLE;

        private StubAvailabilityServer(HttpServer server, ExecutorService executor) {
            this.server = server;
            this.executor = executor;
        }

        static StubAvailabilityServer start() {
            try {
                HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
                ExecutorService executor = Executors.newCachedThreadPool();
                StubAvailabilityServer stub = new StubAvailabilityServer(server, executor);
                server.setExecutor(executor);
                server.createContext("/v1/professionals", stub::handle);
                server.start();
                return stub;
            } catch (IOException exception) {
                throw new UncheckedIOException(exception);
            }
        }

        void respondWith(Behavior newBehavior) {
            behavior = newBehavior;
            requests.set(0);
        }

        int requestCount() {
            return requests.get();
        }

        String baseUrl() {
            return "http://localhost:" + server.getAddress().getPort();
        }

        void stop() {
            server.stop(0);
            executor.shutdownNow();
        }

        private void handle(HttpExchange exchange) throws IOException {
            int attempt = requests.incrementAndGet();
            if (behavior == Behavior.SLOW) {
                try {
                    Thread.sleep(300);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            }

            boolean fail = behavior == Behavior.ALWAYS_FAIL
                    || (behavior == Behavior.FAIL_TWICE_THEN_AVAILABLE && attempt <= 2);
            int status = fail ? 503 : 200;
            byte[] body = (fail ? "{\"error\":\"temporarily unavailable\"}" : "{\"available\":true}")
                    .getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            try (exchange) {
                exchange.sendResponseHeaders(status, body.length);
                exchange.getResponseBody().write(body);
            } catch (IOException ignoredWhenClientTimedOut) {
                // A timeout test intentionally closes the client side before the delayed response is written.
            }
        }
    }
}
