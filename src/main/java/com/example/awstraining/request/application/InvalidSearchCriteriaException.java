package com.example.awstraining.request.application;

/**
 * Indicates that open-work pagination is outside the supported safe bounds.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public class InvalidSearchCriteriaException extends IllegalArgumentException {

    public InvalidSearchCriteriaException(String message) {
        super(message);
    }
}
