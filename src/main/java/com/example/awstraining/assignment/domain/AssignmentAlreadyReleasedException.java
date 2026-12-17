package com.example.awstraining.assignment.domain;

/**
 * Indicates that an already released assignment cannot be released a second time.
 *
 * @author Mehmet Aksit
 * @since 2026-12-17
 */
public class AssignmentAlreadyReleasedException extends IllegalStateException {

    public AssignmentAlreadyReleasedException() {
        super("Assignment has already been released");
    }
}
