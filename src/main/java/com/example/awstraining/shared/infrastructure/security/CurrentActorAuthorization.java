package com.example.awstraining.shared.infrastructure.security;

import com.example.awstraining.identity.domain.UserRole;
import com.example.awstraining.request.domain.ServiceRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Enforces actor identity and resource ownership after coarse URL authorization.
 * In secure mode, the JWT subject is the platform user's UUID and request bodies
 * cannot impersonate another customer or professional.
 *
 * @author Mehmet Aksit
 * @since 2026-12-22
 */
@Component
public class CurrentActorAuthorization {

    private static final String ROLE_PREFIX = "ROLE_";
    private final boolean securityEnabled;

    public CurrentActorAuthorization(@Value("${app.security.enabled:false}") boolean securityEnabled) {
        this.securityEnabled = securityEnabled;
    }

    /**
     * Returns the effective actor identifier. Local mode keeps explicit demo IDs;
     * secure mode requires the body ID to match the signed token subject.
     */
    public UUID effectiveActorId(UUID suppliedActorId, UserRole requiredRole) {
        if (!securityEnabled) {
            return suppliedActorId;
        }

        Authentication authentication = currentAuthentication();
        if (hasRole(authentication, UserRole.OPERATIONS_ADMIN)) {
            return suppliedActorId;
        }
        if (!hasRole(authentication, requiredRole)) {
            throw new AccessDeniedException("The authenticated actor does not have the required role");
        }

        UUID authenticatedActorId = parseSubject(authentication.getName());
        if (!authenticatedActorId.equals(suppliedActorId)) {
            throw new AccessDeniedException("The request actor must match the authenticated token subject");
        }
        return authenticatedActorId;
    }

    /** Allows customers to access only their own request; operations admins may investigate any request. */
    public void requireCustomerOwnership(ServiceRequest request) {
        if (!securityEnabled) {
            return;
        }

        Authentication authentication = currentAuthentication();
        if (hasRole(authentication, UserRole.OPERATIONS_ADMIN)) {
            return;
        }
        if (!hasRole(authentication, UserRole.CUSTOMER)) {
            throw new AccessDeniedException("Only a customer or operations admin may access this request");
        }

        UUID authenticatedCustomerId = parseSubject(authentication.getName());
        if (!authenticatedCustomerId.equals(request.getCustomerId())) {
            throw new AccessDeniedException("Customers may access only their own service requests");
        }
    }

    private Authentication currentAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("An authenticated actor is required");
        }
        return authentication;
    }

    private boolean hasRole(Authentication authentication, UserRole role) {
        String expectedAuthority = ROLE_PREFIX + role.name();
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(expectedAuthority::equals);
    }

    private UUID parseSubject(String subject) {
        try {
            return UUID.fromString(subject);
        } catch (IllegalArgumentException exception) {
            throw new AccessDeniedException("The JWT subject must be a platform user UUID", exception);
        }
    }
}
