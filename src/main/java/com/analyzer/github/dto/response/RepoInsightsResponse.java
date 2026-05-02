package com.analyzer.github.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * Repository insights response for GET /api/github/repos/{username}.
 * Provides a detailed breakdown of all public repositories.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Repository insights for a GitHub user")
public class RepoInsightsResponse {

    @Schema(description = "GitHub username", example = "octocat")
    private String username;

    @Schema(description = "Total number of public repositories", example = "30")
    private Integer totalRepos;

    @Schema(description = "Number of original repositories", example = "22")
    private Integer originalRepos;

    @Schema(description = "Number of forked repositories", example = "8")
    private Integer forkedRepos;

    @Schema(description = "Total cumulative stars", example = "1200")
    private Integer totalStars;

    @Schema(description = "Total cumulative forks", example = "340")
    private Integer totalForks;

    @Schema(description = "Language usage distribution (language -> repo count)")
    private Map<String, Long> languageDistribution;

    @Schema(description = "Most starred repository name", example = "Hello-World")
    private String mostStarredRepo;

    @Schema(description = "Stars on the most starred repository", example = "800")
    private Integer mostStarredRepoStars;

    @Schema(description = "Most recently active repository name")
    private String mostRecentlyActiveRepo;

    @Schema(description = "Last push date of the most recently active repository")
    private OffsetDateTime lastActivityDate;

    @Schema(description = "Summary of each individual repository")
    private List<RepoSummary> repositories;

    /**
     * Summary details for a single repository.
     */
    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Summary for an individual repository")
    public static class RepoSummary {

        @Schema(description = "Repository name", example = "spring-boot-demo")
        private String name;

        @Schema(description = "Repository description")
        private String description;

        @Schema(description = "Primary programming language", example = "Java")
        private String language;

        @Schema(description = "Star count", example = "45")
        private Integer stars;

        @Schema(description = "Fork count", example = "12")
        private Integer forks;

        @Schema(description = "Whether this is a forked repository", example = "false")
        private boolean fork;

        @Schema(description = "GitHub URL of the repository")
        private String url;

        @Schema(description = "Date of last push/commit")
        private OffsetDateTime lastPushedAt;

        @Schema(description = "Repository topics/tags", example = "[\"spring-boot\", \"java\", \"microservices\"]")
        private List<String> topics;
    }
}