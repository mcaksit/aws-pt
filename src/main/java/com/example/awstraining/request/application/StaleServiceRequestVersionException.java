package com.example.awstraining.request.application;

import java.util.UUID;

/**
 * Indicates that a client attempted to overwrite a request using an outdated version.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public class StaleServiceRequestVersionException extends RuntimeException {

    public StaleServiceRequestVersionException(UUID requestId, long expected, long actual) {
        super("Service request " + requestId + " version is stale: expected " + expected + " but was " + actual);
    }
}
