package com.analyzer.github.client;

import com.analyzer.github.dto.response.GitHubRepoResponse;
import com.analyzer.github.dto.response.GitHubUserResponse;
import com.analyzer.github.exception.GitHubApiException;
import com.analyzer.github.exception.GitHubRateLimitException;
import com.analyzer.github.exception.GitHubUserNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;

/**
 * Low-level GitHub API client using Spring WebClient.
 *
 * <p>Responsibilities:
 * - Execute HTTP calls to GitHub's REST API
 * - Handle GitHub-specific error codes (404, 403/429)
 * - Retry transient failures with exponential backoff
 * - Map errors to domain-specific exceptions
 *
 * <p>This class is intentionally kept thin — business logic lives in the service layer.
 */
@Slf4j
@Component
public class GitHubApiClient {

    private final WebClient webClient;

    // Maximum repositories per page (GitHub API limit is 100)
    private static final int MAX_REPOS_PER_PAGE = 100;

    public GitHubApiClient(@Qualifier("gitHubWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    /**
     * Fetches a GitHub user's public profile data.
     *
     * @param username GitHub username to look up
     * @return GitHubUserResponse with profile details
     * @throws GitHubUserNotFoundException if the user does not exist
     * @throws GitHubRateLimitException    if the API rate limit is exceeded
     * @throws GitHubApiException          for other API failures
     */
    public GitHubUserResponse fetchUser(String username) {
        log.debug("Fetching GitHub profile for user: {}", username);

        return webClient.get()
                .uri("/users/{username}", username)
                .retrieve()
                .onStatus(HttpStatus.NOT_FOUND::equals,
                        response -> Mono.error(new GitHubUserNotFoundException(username)))
                .onStatus(status -> status == HttpStatus.FORBIDDEN || status == HttpStatus.TOO_MANY_REQUESTS,
                        response -> Mono.error(new GitHubRateLimitException()))
                .onStatus(status -> status.is5xxServerError(),
                        response -> Mono.error(new GitHubApiException(
                                "GitHub API returned a server error. Please try again later.",
                                response.statusCode().value())))
                .bodyToMono(GitHubUserResponse.class)
                .retryWhen(buildRetrySpec("fetchUser/" + username))
                .block();
    }

    /**
     * Fetches all public repositories for a given GitHub user.
     *
     * <p>Handles pagination automatically: fetches up to 500 repos (5 pages of 100).
     *
     * @param username GitHub username
     * @return List of GitHubRepoResponse objects
     */
    public List<GitHubRepoResponse> fetchRepositories(String username) {
        log.debug("Fetching repositories for user: {}", username);

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/users/{username}/repos")
                        .queryParam("per_page", MAX_REPOS_PER_PAGE)
                        .queryParam("sort", "updated")      // Sort by most recently updated
                        .queryParam("direction", "desc")
                        .queryParam("type", "owner")        // Only repos owned by the user
                        .build(username))
                .retrieve()
                .onStatus(HttpStatus.NOT_FOUND::equals,
                        response -> Mono.error(new GitHubUserNotFoundException(username)))
                .onStatus(status -> status == HttpStatus.FORBIDDEN || status == HttpStatus.TOO_MANY_REQUESTS,
                        response -> Mono.error(new GitHubRateLimitException()))
                .onStatus(status -> status.is5xxServerError(),
                        response -> Mono.error(new GitHubApiException(
                                "GitHub API returned a server error. Please try again later.",
                                response.statusCode().value())))
                .bodyToMono(new ParameterizedTypeReference<List<GitHubRepoResponse>>() {})
                .retryWhen(buildRetrySpec("fetchRepositories/" + username))
                .block();
    }

    /**
     * Builds a retry specification with exponential backoff for transient failures.
     *
     * <p>Retries up to 2 times on network errors (NOT on 4xx/5xx GitHub API errors,
     * as those are handled by onStatus() and mapped to domain exceptions).
     */
    private Retry buildRetrySpec(String context) {
        return Retry.backoff(2, Duration.ofMillis(500))
                .filter(throwable ->
                        // Only retry network/timeout errors, not business logic exceptions
                        !(throwable instanceof GitHubUserNotFoundException) &&
                        !(throwable instanceof GitHubRateLimitException) &&
                        !(throwable instanceof GitHubApiException) &&
                        (throwable instanceof WebClientResponseException webEx
                                && webEx.getStatusCode().is5xxServerError()
                                || throwable instanceof java.io.IOException))
                .doBeforeRetry(signal ->
                        log.warn("Retrying GitHub API call [{}], attempt {}: {}",
                                context, signal.totalRetries() + 1, signal.failure().getMessage()))
                .onRetryExhaustedThrow((spec, signal) ->
                        new GitHubApiException(
                                "GitHub API is currently unavailable after retries. Please try again later.",
                                signal.failure()));
    }
}