package com.analyzer.github.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * General exception for GitHub API communication failures.
 * Covers network timeouts, 5xx server errors, and unexpected responses.
 */
@ResponseStatus(HttpStatus.BAD_GATEWAY)
public class GitHubApiException extends RuntimeException {

	private static final long serialVersionUID = 5226839004836350170L;
	private final int httpStatus;

    public GitHubApiException(String message) {
        super(message);
        this.httpStatus = 502;
    }

    public GitHubApiException(String message, int httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public GitHubApiException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = 502;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}