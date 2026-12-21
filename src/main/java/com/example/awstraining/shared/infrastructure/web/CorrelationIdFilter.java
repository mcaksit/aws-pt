package com.example.awstraining.shared.infrastructure.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

/**
 * Gives every HTTP request one correlation identifier and writes a safe completion log.
 *
 * <p>A servlet filter runs before a request reaches a controller and again after the
 * controller returns. This makes it the correct place for behavior that must apply to
 * every endpoint, including Actuator and error responses. {@link OncePerRequestFilter}
 * provides Spring's "run once per request" behavior so this class does not have to
 * implement the lower-level servlet-filter lifecycle itself.</p>
 *
 * <p>The identifier connects an incoming request, its response, error body, and log lines.
 * Request bodies and query values are deliberately excluded from the completion log to
 * reduce the risk of recording passwords, tokens, personal data, or other sensitive input.</p>
 *
 * @author Mehmet Aksit
 * @since 2026-12-21
 */
// @Component registers this class as a Spring-managed bean. Spring Boot then discovers
// the OncePerRequestFilter bean and adds it to the web application's servlet filter chain.
@Component
// @Order controls this filter's position relative to other ordered filters.
// HIGHEST_PRECEDENCE is the earliest standard order value, so the correlation ID exists
// before controllers, exception handling, and later filters produce logs or responses.
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    // Public constants prevent the filter and exception handler from spelling the same
    // protocol/header and request-attribute names differently.
    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    public static final String CORRELATION_ID_ATTRIBUTE = "correlationId";

    // SLF4J keeps this class independent from a specific logging implementation.
    private static final Logger LOGGER = LoggerFactory.getLogger(CorrelationIdFilter.class);

    // @Override tells the compiler that this method implements the extension point defined
    // by OncePerRequestFilter. A spelling or signature mistake therefore fails compilation.
    @Override
    protected void doFilterInternal(
            // Represents the incoming method, path, headers, attributes, and body.
            HttpServletRequest request,
            // Represents the outgoing status, headers, and body.
            HttpServletResponse response,
            // Continues processing through the remaining filters and finally the controller.
            FilterChain filterChain) throws ServletException, IOException {
        // Preserve a caller-supplied ID when one exists. This lets an API gateway or another
        // service keep the same identifier across a synchronous request chain.
        String correlationId = Optional.ofNullable(request.getHeader(CORRELATION_ID_HEADER))
                // Remove accidental surrounding spaces before checking or storing the value.
                .map(String::trim)
                // Treat a blank header as missing rather than propagating an unusable ID.
                .filter(value -> !value.isEmpty())
                // A direct/local call may not have an upstream ID, so create a unique one.
                .orElseGet(() -> UUID.randomUUID().toString());

        // nanoTime is monotonic and intended for elapsed-time measurement. Current clock
        // changes therefore cannot make the calculated request duration negative.
        long startedAt = System.nanoTime();

        // Store the value on the current servlet request so centralized exception handling
        // can add the same ID to an ApiErrorResponse without regenerating it.
        request.setAttribute(CORRELATION_ID_ATTRIBUTE, correlationId);

        // Return the identifier to the caller for use in support or troubleshooting.
        response.setHeader(CORRELATION_ID_HEADER, correlationId);

        // MDC is per-thread diagnostic context. The logging pattern reads this value and
        // automatically includes it in log records written while this request is processed.
        MDC.put(CORRELATION_ID_ATTRIBUTE, correlationId);

        try {
            // Without this call the request would stop here and never reach the controller.
            filterChain.doFilter(request, response);
        } finally {
            // finally executes for both success and failure, so failed requests are observable
            // and MDC cleanup is not skipped when an exception leaves the downstream chain.
            long durationMillis = (System.nanoTime() - startedAt) / 1_000_000;

            // Parameterized logging avoids string construction when the level is disabled.
            // Only operational metadata is logged; request/response bodies are not included.
            LOGGER.info(
                    "http_request_completed method={} path={} status={} durationMs={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    durationMillis);

            // Servlet-container threads are reused. Removing the value prevents the next
            // unrelated request on the same thread from inheriting this request's ID.
            MDC.remove(CORRELATION_ID_ATTRIBUTE);
        }
    }
}
