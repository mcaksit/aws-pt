package com.example.awstraining.shared.infrastructure.web;

import com.example.awstraining.assignment.application.ServiceRequestNotAvailableException;
import com.example.awstraining.assignment.application.ProfessionalNotAvailableException;
import com.example.awstraining.assignment.application.AvailabilityServiceUnavailableException;
import com.example.awstraining.request.application.ServiceRequestNotFoundException;
import com.example.awstraining.request.application.InvalidSearchCriteriaException;
import com.example.awstraining.request.application.StaleServiceRequestVersionException;
import com.example.awstraining.request.domain.DraftModificationNotAllowedException;
import com.example.awstraining.request.domain.InvalidRequestTransitionException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Converts expected application and input failures into one stable HTTP error contract.
 * Unexpected failures are deliberately not converted here, so they remain visible to monitoring.
 *
 * @author Mehmet Aksit
 * @since 2026-12-18
 */
@RestControllerAdvice
public class GlobalApiExceptionHandler {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";

    @ExceptionHandler(ServiceRequestNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            ServiceRequestNotFoundException exception,
            HttpServletRequest request) {
        return response(
                HttpStatus.NOT_FOUND,
                "REQUEST_NOT_FOUND",
                exception.getMessage(),
                List.of(),
                request);
    }

    @ExceptionHandler(ServiceRequestNotAvailableException.class)
    public ResponseEntity<ApiErrorResponse> handleNotAvailable(
            ServiceRequestNotAvailableException exception,
            HttpServletRequest request) {
        return response(
                HttpStatus.CONFLICT,
                "REQUEST_ALREADY_CLAIMED",
                exception.getMessage(),
                List.of(),
                request);
    }

    @ExceptionHandler(ProfessionalNotAvailableException.class)
    public ResponseEntity<ApiErrorResponse> handleProfessionalNotAvailable(
            ProfessionalNotAvailableException exception,
            HttpServletRequest request) {
        return response(
                HttpStatus.CONFLICT,
                "PROFESSIONAL_NOT_AVAILABLE",
                exception.getMessage(),
                List.of(),
                request);
    }

    @ExceptionHandler(AvailabilityServiceUnavailableException.class)
    public ResponseEntity<ApiErrorResponse> handleAvailabilityServiceUnavailable(
            AvailabilityServiceUnavailableException exception,
            HttpServletRequest request) {
        return response(
                HttpStatus.SERVICE_UNAVAILABLE,
                "AVAILABILITY_SERVICE_UNAVAILABLE",
                exception.getMessage(),
                List.of(),
                request);
    }

    @ExceptionHandler({StaleServiceRequestVersionException.class, ObjectOptimisticLockingFailureException.class})
    public ResponseEntity<ApiErrorResponse> handleStaleVersion(
            RuntimeException exception,
            HttpServletRequest request) {
        return response(
                HttpStatus.CONFLICT,
                "STALE_VERSION",
                "The service request was changed by another operation; reload it and try again",
                List.of(),
                request);
    }

    @ExceptionHandler(DraftModificationNotAllowedException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidDraftModification(
            DraftModificationNotAllowedException exception,
            HttpServletRequest request) {
        return response(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "INVALID_STATE_TRANSITION",
                exception.getMessage(),
                List.of(),
                request);
    }

    @ExceptionHandler(InvalidRequestTransitionException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidTransition(
            InvalidRequestTransitionException exception,
            HttpServletRequest request) {
        return response(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "INVALID_STATE_TRANSITION",
                exception.getMessage(),
                List.of(),
                request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {
        List<FieldViolation> violations = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldViolation(error.getField(), error.getDefaultMessage()))
                .toList();

        return response(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_FAILED",
                "Request validation failed",
                violations,
                request);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiErrorResponse> handleInvalidRequest(
            Exception exception,
            HttpServletRequest request) {
        return response(
                HttpStatus.BAD_REQUEST,
                "INVALID_REQUEST",
                "The request contains malformed or invalid values",
                List.of(),
                request);
    }

    @ExceptionHandler(InvalidSearchCriteriaException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidSearchCriteria(
            InvalidSearchCriteriaException exception,
            HttpServletRequest request) {
        return response(
                HttpStatus.BAD_REQUEST,
                "INVALID_SEARCH_CRITERIA",
                exception.getMessage(),
                List.of(),
                request);
    }

    private ResponseEntity<ApiErrorResponse> response(
            HttpStatus status,
            String code,
            String message,
            List<FieldViolation> violations,
            HttpServletRequest request) {
        String correlationId = Optional.ofNullable(request.getHeader(CORRELATION_ID_HEADER))
                .filter(value -> !value.isBlank())
                .orElseGet(() -> UUID.randomUUID().toString());
        String traceId = Optional.ofNullable(request.getAttribute("traceId"))
                .map(Object::toString)
                .orElse(null);

        ApiErrorResponse body = new ApiErrorResponse(
                Instant.now(),
                status.value(),
                code,
                message,
                request.getRequestURI(),
                correlationId,
                traceId,
                violations);

        return ResponseEntity.status(status)
                .header(CORRELATION_ID_HEADER, correlationId)
                .body(body);
    }
}
