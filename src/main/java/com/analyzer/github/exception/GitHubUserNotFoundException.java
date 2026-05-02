package com.analyzer.github.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a GitHub user is not found (HTTP 404 from GitHub API).
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class GitHubUserNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	private final String username;

    public GitHubUserNotFoundException(String username) {
        super(String.format("GitHub user '%s' was not found. Please verify the username.", username));
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}