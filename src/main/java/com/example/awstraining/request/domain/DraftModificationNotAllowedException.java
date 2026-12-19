package com.example.awstraining.request.domain;

/**
 * Indicates that editable draft fields were changed after the request left DRAFT state.
 * A dedicated exception describes the violated rule more clearly than a generic state error.
 *
 * @author Mehmet Aksit
 * @since 2026-12-19
 */
public class DraftModificationNotAllowedException extends IllegalStateException {

    public DraftModificationNotAllowedException(ServiceRequestStatus status) {
        super("Service request cannot be edited while in " + status + " status");
    }
}
