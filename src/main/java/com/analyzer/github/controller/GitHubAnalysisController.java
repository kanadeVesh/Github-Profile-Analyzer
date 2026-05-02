package com.analyzer.github.controller;

import com.analyzer.github.dto.response.ErrorResponse;
import com.analyzer.github.dto.response.ProfileAnalysisResponse;
import com.analyzer.github.dto.response.RepoInsightsResponse;
import com.analyzer.github.service.GitHubAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for GitHub Profile Analysis endpoints.
 *
 * <p>Base path: /api/github
 *
 * <p>Endpoints:
 * <ul>
 *   <li>GET /api/github/analyze/{username} — Full profile analysis</li>
 *   <li>GET /api/github/repos/{username}   — Repository insights</li>
 * </ul>
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/github")
@RequiredArgsConstructor
@Tag(name = "GitHub Profile Analyzer", description = "APIs for analyzing GitHub user profiles, repositories, and developer metrics")
public class GitHubAnalysisController {

    private final GitHubAnalysisService analysisService;

    // ─── Validation Pattern ───────────────────────────────────────────────────
    // GitHub usernames: alphanumeric + hyphens, 1–39 chars, cannot start/end with hyphen
    private static final String USERNAME_PATTERN = "^[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$";

    /**
     * Performs a comprehensive analysis of a GitHub user's profile.
     */
    @GetMapping("/analyze/{username}")
    @Operation(
            summary = "Analyze GitHub Profile",
            description = """
                    Performs a complete analysis of a GitHub user's public profile including:
                    - Profile statistics (followers, repos, etc.)
                    - Repository insights (languages, stars, activity)
                    - Skill detection based on programming languages
                    - Developer score (0–100) with level classification
                    - Personalized improvement recommendations
                    
                    **Responses are cached for 5 minutes** to minimize GitHub API usage.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Profile analysis completed successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProfileAnalysisResponse.class),
                            examples = @ExampleObject(name = "Sample Response", value = """
                                    {
                                      "username": "octocat",
                                      "name": "The Octocat",
                                      "bio": "GitHub mascot",
                                      "location": "San Francisco, CA",
                                      "followers": 8500,
                                      "following": 9,
                                      "publicRepos": 8,
                                      "accountAgeDays": 5200,
                                      "originalRepos": 6,
                                      "forkedRepos": 2,
                                      "totalStars": 1200,
                                      "topLanguages": ["Ruby", "Shell", "JavaScript"],
                                      "detectedSkills": ["Backend Development", "DevOps", "Shell Scripting"],
                                      "primaryStrength": "Backend Development",
                                      "score": 72,
                                      "level": "Advanced",
                                      "scoreBreakdown": {
                                        "repoScore": 12,
                                        "starScore": 25,
                                        "followerScore": 25,
                                        "activityScore": 10
                                      },
                                      "suggestions": [
                                        "Add more project descriptions to your repositories",
                                        "Consider adding frontend projects to expand your skill set"
                                      ]
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "GitHub user not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "429",
                    description = "GitHub API rate limit exceeded",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "502",
                    description = "GitHub API is unavailable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<ProfileAnalysisResponse> analyzeProfile(
            @PathVariable
            @Parameter(
                    description = "GitHub username to analyze",
                    example = "torvalds",
                    required = true
            )
            @NotBlank(message = "Username must not be blank")
            @Size(min = 1, max = 39, message = "Username must be between 1 and 39 characters")
            @Pattern(regexp = USERNAME_PATTERN,
                    message = "Invalid GitHub username format. Must be alphanumeric with hyphens.")
            String username) {

        log.info("Received request: GET /api/github/analyze/{}", username);

        ProfileAnalysisResponse response = analysisService.analyzeProfile(username);
        return ResponseEntity.ok(response);
    }

    /**
     * Returns detailed repository insights for a GitHub user.
     */
    @GetMapping("/repos/{username}")
    @Operation(
            summary = "Get Repository Insights",
            description = """
                    Fetches and analyzes all public repositories for a GitHub user, returning:
                    - Repository statistics (total, original vs forked)
                    - Language distribution across all repos
                    - Most starred and most recently active repository
                    - Per-repository details sorted by star count
                    
                    **Responses are cached for 5 minutes.**
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Repository insights retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RepoInsightsResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "GitHub user not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "429",
                    description = "GitHub API rate limit exceeded",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "502",
                    description = "GitHub API is unavailable",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<RepoInsightsResponse> getRepositoryInsights(
            @PathVariable
            @Parameter(
                    description = "GitHub username",
                    example = "octocat",
                    required = true
            )
            @NotBlank(message = "Username must not be blank")
            @Size(min = 1, max = 39, message = "Username must be between 1 and 39 characters")
            @Pattern(regexp = USERNAME_PATTERN,
                    message = "Invalid GitHub username format. Must be alphanumeric with hyphens.")
            String username) {

        log.info("Received request: GET /api/github/repos/{}", username);

        RepoInsightsResponse response = analysisService.getRepositoryInsights(username);
        return ResponseEntity.ok(response);
    }
}