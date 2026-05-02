package com.analyzer.github.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standard error response structure for all API error scenarios.
 * Provides consistent, informative error messages to API consumers.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard error response")
public class ErrorResponse {

    @Schema(description = "HTTP status code", example = "404")
    private int status;

    @Schema(description = "Short error type", example = "USER_NOT_FOUND")
    private String error;

    @Schema(description = "Human-readable error message", example = "GitHub user 'xyz' was not found")
    private String message;

    @Schema(description = "Request path that caused the error", example = "/api/github/analyze/xyz")
    private String path;

    @Schema(description = "Timestamp when the error occurred")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    @Schema(description = "Validation errors (for input validation failures)")
    private List<FieldError> fieldErrors;

    /**
     * Represents a single field-level validation error.
     */
    @Data
    @Builder
    @Schema(description = "Field-level validation error detail")
    public static class FieldError {
        @Schema(description = "Name of the invalid field", example = "username")
        private String field;

        @Schema(description = "Rejected value", example = "")
        private String rejectedValue;

        @Schema(description = "Reason for rejection", example = "must not be blank")
        private String message;
    }
}