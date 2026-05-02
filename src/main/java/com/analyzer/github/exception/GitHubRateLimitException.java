package com.analyzer.github.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when GitHub API rate limit is exceeded (HTTP 403/429).
 *
 * <p>Solution: Provide a GitHub personal access token via GITHUB_TOKEN environment variable
 * to increase the limit from 60 to 5000 requests/hour.
 */
@ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
public class GitHubRateLimitException extends RuntimeException {

	private static final long serialVersionUID = -2417804366098261434L;

	public GitHubRateLimitException() {
        super("GitHub API rate limit exceeded. Please provide a GitHub personal access token " +
              "via GITHUB_TOKEN environment variable to increase the limit to 5000 req/hour.");
    }

    public GitHubRateLimitException(String message) {
        super(message);
    }
}