package com.analyzer.github.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Comprehensive GitHub profile analysis response.
 * This is the primary response object for GET /api/github/analyze/{username}.
 *
 * <p>Contains profile data, skill detection, developer score,
 * and actionable improvement recommendations.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Complete GitHub profile analysis result")
public class ProfileAnalysisResponse {

    // ─── Profile Information ──────────────────────────────────────────────────

    @Schema(description = "GitHub username", example = "torvalds")
    private String username;

    @Schema(description = "Full display name", example = "Linus Torvalds")
    private String name;

    @Schema(description = "Profile bio")
    private String bio;

    @Schema(description = "Location", example = "Portland, OR")
    private String location;

    @Schema(description = "Avatar URL")
    private String avatarUrl;

    @Schema(description = "GitHub profile URL")
    private String profileUrl;

    @Schema(description = "Number of followers", example = "150000")
    private Integer followers;

    @Schema(description = "Number of accounts followed", example = "200")
    private Integer following;

    @Schema(description = "Total public repositories", example = "42")
    private Integer publicRepos;

    @Schema(description = "Account creation year", example = "2011")
    private Integer accountAgeDays;

    // ─── Repository Insights ─────────────────────────────────────────────────

    @Schema(description = "Total non-forked (original) repositories", example = "30")
    private Integer originalRepos;

    @Schema(description = "Total forked repositories", example = "12")
    private Integer forkedRepos;

    @Schema(description = "Cumulative stars across all repositories", example = "4500")
    private Integer totalStars;

    @Schema(description = "Cumulative forks across all repositories", example = "890")
    private Integer totalForks;

    @Schema(description = "Name of the most starred repository", example = "linux")
    private String mostStarredRepo;

    @Schema(description = "Stars on the most starred repository", example = "160000")
    private Integer mostStarredRepoStars;

    @Schema(description = "Most recently active repository name", example = "subsurface")
    private String mostRecentlyActiveRepo;

    @Schema(description = "Language distribution: language -> number of repos using it")
    private Map<String, Long> languageDistribution;

    @Schema(description = "Top 5 most-used programming languages", example = "[\"C\", \"Python\", \"Shell\"]")
    private List<String> topLanguages;

    // ─── Skill Detection ─────────────────────────────────────────────────────

    @Schema(description = "Detected technical skills based on languages and topics",
            example = "[\"Systems Programming\", \"DevOps\", \"Scripting\"]")
    private List<String> detectedSkills;

    @Schema(description = "Primary technical strength area", example = "Systems Programming")
    private String primaryStrength;

    // ─── Developer Score ─────────────────────────────────────────────────────

    @Schema(description = "Developer score on a 0-100 scale", example = "78")
    private Integer score;

    @Schema(description = "Developer level based on score",
            example = "Advanced", allowableValues = {"Beginner", "Intermediate", "Advanced"})
    private String level;

    @Schema(description = "Score breakdown by category")
    private ScoreBreakdown scoreBreakdown;

    // ─── Recommendations ─────────────────────────────────────────────────────

    @Schema(description = "Actionable suggestions to improve GitHub profile",
            example = "[\"Add more documentation to repositories\", \"Improve commit consistency\"]")
    private List<String> suggestions;

    /**
     * Detailed breakdown of the developer score by component.
     */
    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "Breakdown of the developer score by component (each out of its max)")
    public static class ScoreBreakdown {

        @Schema(description = "Score from repository count (max 25)", example = "20")
        private Integer repoScore;

        @Schema(description = "Score from total stars received (max 30)", example = "25")
        private Integer starScore;

        @Schema(description = "Score from follower count (max 25)", example = "18")
        private Integer followerScore;

        @Schema(description = "Score from recent commit activity (max 20)", example = "15")
        private Integer activityScore;
    }
}