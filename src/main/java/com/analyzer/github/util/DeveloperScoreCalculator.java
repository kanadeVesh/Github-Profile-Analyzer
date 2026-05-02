package com.analyzer.github.util;

import com.analyzer.github.dto.response.GitHubRepoResponse;
import com.analyzer.github.dto.response.GitHubUserResponse;
import com.analyzer.github.dto.response.ProfileAnalysisResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Developer Score Calculator
 *
 * <p>Computes a 0–100 developer score based on four weighted components:
 *
 * <pre>
 * ┌─────────────────────┬───────┬─────────────────────────────────────────────┐
 * │ Component           │ Weight│ Logic                                        │
 * ├─────────────────────┼───────┼─────────────────────────────────────────────┤
 * │ Repository Count    │  25%  │ log scale; caps at 25 for 50+ repos         │
 * │ Stars Received      │  30%  │ log scale; caps at 30 for 500+ total stars  │
 * │ Follower Count      │  25%  │ log scale; caps at 25 for 500+ followers    │
 * │ Activity Recency    │  20%  │ last push date; full score if within 30 days│
 * └─────────────────────┴───────┴─────────────────────────────────────────────┘
 *
 * Level Thresholds:
 *   0–35   → Beginner
 *   36–65  → Intermediate
 *   66–100 → Advanced
 * </pre>
 */
@Slf4j
@Component
public class DeveloperScoreCalculator {

    @Value("${scoring.thresholds.beginner-max:35}")
    private int beginnerMax;

    @Value("${scoring.thresholds.intermediate-max:65}")
    private int intermediateMax;

    // ─── Scoring Caps (maximum raw score per component) ──────────────────────
    private static final int MAX_REPO_SCORE       = 25;
    private static final int MAX_STAR_SCORE       = 30;
    private static final int MAX_FOLLOWER_SCORE   = 25;
    private static final int MAX_ACTIVITY_SCORE   = 20;

    // ─── Thresholds for "perfect score" in each component ────────────────────
    private static final int REPOS_FOR_MAX_SCORE      = 50;
    private static final int STARS_FOR_MAX_SCORE      = 500;
    private static final int FOLLOWERS_FOR_MAX_SCORE  = 500;
    //private static final int DAYS_FOR_ZERO_ACTIVITY   = 365;  // Inactive for >1 year = 0 points

    /**
     * Calculate a comprehensive developer score.
     *
     * @param user  GitHub user profile data
     * @param repos List of the user's repositories
     * @return ScoreResult with total score, level, and per-component breakdown
     */
    public ScoreResult calculate(GitHubUserResponse user, List<GitHubRepoResponse> repos) {
        int repoScore     = calculateRepoScore(user.getPublicRepos());
        int starScore     = calculateStarScore(repos);
        int followerScore = calculateFollowerScore(user.getFollowers());
        int activityScore = calculateActivityScore(repos);

        int totalScore = repoScore + starScore + followerScore + activityScore;
        totalScore = Math.min(100, Math.max(0, totalScore));  // Clamp to [0, 100]

        String level = determineLevel(totalScore);

        log.debug("Score for {}: repos={}, stars={}, followers={}, activity={}, total={}",
                user.getLogin(), repoScore, starScore, followerScore, activityScore, totalScore);

        return new ScoreResult(
                totalScore,
                level,
                ProfileAnalysisResponse.ScoreBreakdown.builder()
                        .repoScore(repoScore)
                        .starScore(starScore)
                        .followerScore(followerScore)
                        .activityScore(activityScore)
                        .build()
        );
    }

    /**
     * Repo count score: uses log scale to prevent runaway scores.
     * 1 repo → ~5pts, 10 repos → ~15pts, 50+ repos → 25pts (max)
     */
    private int calculateRepoScore(int repoCount) {
        if (repoCount <= 0) return 0;
        double ratio = Math.log1p(repoCount) / Math.log1p(REPOS_FOR_MAX_SCORE);
        return (int) Math.min(MAX_REPO_SCORE, ratio * MAX_REPO_SCORE);
    }

    /**
     * Star score: sum all stars, then apply log scale.
     * 10 stars → ~10pts, 100 stars → ~20pts, 500+ stars → 30pts (max)
     */
    private int calculateStarScore(List<GitHubRepoResponse> repos) {
        int totalStars = repos.stream()
                .mapToInt(r -> r.getStargazersCount() != null ? r.getStargazersCount() : 0)
                .sum();

        if (totalStars <= 0) return 0;
        double ratio = Math.log1p(totalStars) / Math.log1p(STARS_FOR_MAX_SCORE);
        return (int) Math.min(MAX_STAR_SCORE, ratio * MAX_STAR_SCORE);
    }

    /**
     * Follower score: log scale rewards community building.
     * 10 followers → ~11pts, 100 followers → ~17pts, 500+ → 25pts (max)
     */
    private int calculateFollowerScore(int followers) {
        if (followers <= 0) return 0;
        double ratio = Math.log1p(followers) / Math.log1p(FOLLOWERS_FOR_MAX_SCORE);
        return (int) Math.min(MAX_FOLLOWER_SCORE, ratio * MAX_FOLLOWER_SCORE);
    }

    /**
     * Activity score: based on how recently the user last pushed code.
     *
     * <pre>
     * Within 30 days   → full 20 pts
     * 31–90 days       → linear decay to 15 pts
     * 91–180 days      → linear decay to 10 pts
     * 181–365 days     → linear decay to 5 pts
     * More than 1 year → 0 pts
     * </pre>
     */
    private int calculateActivityScore(List<GitHubRepoResponse> repos) {
        OffsetDateTime lastPush = repos.stream()
                .filter(r -> r.getPushedAt() != null)
                .map(GitHubRepoResponse::getPushedAt)
                .max(OffsetDateTime::compareTo)
                .orElse(null);

        if (lastPush == null) return 0;

        long daysSinceLastPush = ChronoUnit.DAYS.between(lastPush, OffsetDateTime.now());

        if (daysSinceLastPush <= 30)  return MAX_ACTIVITY_SCORE;               // Full score
        if (daysSinceLastPush <= 90)  return linearDecay(daysSinceLastPush, 30,  90,  15, 20);
        if (daysSinceLastPush <= 180) return linearDecay(daysSinceLastPush, 90,  180, 10, 15);
        if (daysSinceLastPush <= 365) return linearDecay(daysSinceLastPush, 180, 365, 5,  10);

        return 0;  // More than 1 year inactive
    }

    /**
     * Linearly interpolates a score value given a range.
     */
    private int linearDecay(long value, long rangeStart, long rangeEnd, int minScore, int maxScore) {
        double ratio = 1.0 - (double)(value - rangeStart) / (rangeEnd - rangeStart);
        return (int)(minScore + ratio * (maxScore - minScore));
    }

    /**
     * Converts a numeric score to a developer level label.
     */
    private String determineLevel(int score) {
        if (score <= beginnerMax)      return "Beginner";
        if (score <= intermediateMax)  return "Intermediate";
        return "Advanced";
    }

    /**
     * Immutable result object returned by the scoring engine.
     */
    public record ScoreResult(
            int totalScore,
            String level,
            ProfileAnalysisResponse.ScoreBreakdown breakdown
    ) {}
}