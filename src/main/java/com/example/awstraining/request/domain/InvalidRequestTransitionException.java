package com.example.awstraining.request.domain;

/**
 * Indicates that a requested lifecycle change is not valid for the current request state.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public class InvalidRequestTransitionException extends IllegalStateException {

    public InvalidRequestTransitionException(ServiceRequestStatus current, ServiceRequestStatus target) {
        super("Cannot move service request from " + current + " to " + target);
    }
}
