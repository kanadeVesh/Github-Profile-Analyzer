package com.analyzer.github.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * WebClient configuration for GitHub API calls.
 *
 * <p>Configures:
 * - Connection and read timeouts
 * - Default request headers (Accept, Authorization if token present)
 * - Request/Response logging filters for debugging
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class WebClientConfig {

    private final GitHubProperties gitHubProperties;

    @Bean("gitHubWebClient")
    public WebClient gitHubWebClient() {
        // Configure Netty HTTP client with timeouts
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS,
                        gitHubProperties.getWebclient().getConnectTimeout())
                .responseTimeout(Duration.ofMillis(
                        gitHubProperties.getWebclient().getReadTimeout()))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(
                                gitHubProperties.getWebclient().getReadTimeout(),
                                TimeUnit.MILLISECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(
                                gitHubProperties.getWebclient().getConnectTimeout(),
                                TimeUnit.MILLISECONDS)));

        WebClient.Builder builder = WebClient.builder()
                .baseUrl(gitHubProperties.getApi().getBaseUrl())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github.v3+json")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .filter(logRequest())
                .filter(logResponse());

        // Add Authorization header only if a token is configured
        String token = gitHubProperties.getApi().getToken();
        if (StringUtils.hasText(token)) {
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
            log.info("GitHub WebClient configured WITH authentication token (higher rate limits)");
        } else {
            log.warn("GitHub WebClient configured WITHOUT authentication token. " +
                    "Rate limit: 60 req/hour. Set GITHUB_TOKEN env variable for 5000 req/hour.");
        }

        return builder.build();
    }

    /**
     * Logging filter for outgoing requests.
     */
    private ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            log.debug("GitHub API Request: {} {}", clientRequest.method(), clientRequest.url());
            return Mono.just(clientRequest);
        });
    }

    /**
     * Logging filter for incoming responses.
     */
    private ExchangeFilterFunction logResponse() {
        return ExchangeFilterFunction.ofResponseProcessor(clientResponse -> {
            log.debug("GitHub API Response: HTTP {}", clientResponse.statusCode());
            // Log rate limit headers if present
            String remaining = clientResponse.headers().header("X-RateLimit-Remaining")
                    .stream().findFirst().orElse("unknown");
            log.debug("GitHub Rate Limit Remaining: {}", remaining);
            return Mono.just(clientResponse);
        });
    }
}