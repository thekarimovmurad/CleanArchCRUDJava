package com.MyApp.productapi.presentation.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.slf4j.MDC;

import java.time.Instant;
import java.util.List;

import com.MyApp.productapi.infrastructure.web.CorrelationIdFilter;
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        String correlationId,
        List<FieldError> errors
) {

    public record FieldError(String field, String message) {}

    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(Instant.now(), status, error, message, path,
                currentCorrelationId(), null);
    }

    public static ErrorResponse validation(int status, String path, List<FieldError> errors) {
        return new ErrorResponse(Instant.now(), status, "Validation Failed",
                "Request validation failed", path, currentCorrelationId(), errors);
    }

    private static String currentCorrelationId() {
        return MDC.get(CorrelationIdFilter.MDC_KEY);
    }
}