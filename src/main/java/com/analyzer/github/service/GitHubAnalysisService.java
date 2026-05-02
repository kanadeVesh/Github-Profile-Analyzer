package com.analyzer.github.service;

import com.analyzer.github.client.GitHubApiClient;
import com.analyzer.github.dto.response.*;
import com.analyzer.github.util.DeveloperScoreCalculator;
import com.analyzer.github.util.RecommendationEngine;
import com.analyzer.github.util.SkillDetector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service for GitHub profile analysis.
 *
 * <p>Orchestrates data fetching, analysis, scoring, and recommendation generation.
 * Results are cached per username for 5 minutes (configurable in application.yml).
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Fetch user and repository data via {@link GitHubApiClient}</li>
 *   <li>Compute language distribution and top languages</li>
 *   <li>Detect skills via {@link SkillDetector}</li>
 *   <li>Calculate developer score via {@link DeveloperScoreCalculator}</li>
 *   <li>Generate recommendations via {@link RecommendationEngine}</li>
 *   <li>Build and return {@link ProfileAnalysisResponse}</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GitHubAnalysisService {

    private final GitHubApiClient        gitHubApiClient;
    private final SkillDetector          skillDetector;
    private final DeveloperScoreCalculator scoreCalculator;
    private final RecommendationEngine   recommendationEngine;

    /**
     * Performs a full analysis of a GitHub user's profile.
     *
     * <p>Results are cached under the "profileAnalysis" cache for 5 minutes.
     *
     * @param username GitHub username to analyze
     * @return complete profile analysis
     */
    @Cacheable(value = "profileAnalysis", key = "#username.toLowerCase()")
    public ProfileAnalysisResponse analyzeProfile(String username) {
        log.info("Analyzing GitHub profile for: {}", username);

        // ─── 1. Fetch raw data from GitHub ───────────────────────────────────
        GitHubUserResponse user = gitHubApiClient.fetchUser(username);
        List<GitHubRepoResponse> repos = gitHubApiClient.fetchRepositories(username);

        // ─── 2. Repository Statistics ────────────────────────────────────────
        List<GitHubRepoResponse> ownedRepos = repos.stream()
                .filter(r -> !r.isFork())
                .toList();

        int totalStars = repos.stream()
                .mapToInt(r -> r.getStargazersCount() != null ? r.getStargazersCount() : 0)
                .sum();

        int totalForks = repos.stream()
                .mapToInt(r -> r.getForksCount() != null ? r.getForksCount() : 0)
                .sum();

        // Most starred repo
        GitHubRepoResponse mostStarred = repos.stream()
                .max(Comparator.comparingInt(r ->
                        r.getStargazersCount() != null ? r.getStargazersCount() : 0))
                .orElse(null);

        // Most recently active repo (by push date)
        GitHubRepoResponse mostRecentlyActive = repos.stream()
                .filter(r -> r.getPushedAt() != null)
                .max(Comparator.comparing(GitHubRepoResponse::getPushedAt))
                .orElse(null);

        // ─── 3. Language Distribution ────────────────────────────────────────
        Map<String, Long> languageDistribution = repos.stream()
                .filter(r -> r.getLanguage() != null && !r.getLanguage().isBlank())
                .collect(Collectors.groupingBy(
                        GitHubRepoResponse::getLanguage,
                        Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new));

        List<String> topLanguages = new ArrayList<>(languageDistribution.keySet())
                .stream()
                .limit(5)
                .toList();

        // ─── 4. Skill Detection ───────────────────────────────────────────────
        List<String> detectedSkills = skillDetector.detectSkills(topLanguages);
        String primaryStrength = skillDetector.determinePrimaryStrength(topLanguages);

        // ─── 5. Developer Score ───────────────────────────────────────────────
        DeveloperScoreCalculator.ScoreResult scoreResult = scoreCalculator.calculate(user, repos);

        // ─── 6. Recommendations ───────────────────────────────────────────────
        List<String> suggestions = recommendationEngine.generateRecommendations(
                user, repos, topLanguages, scoreResult.totalScore());

        // ─── 7. Account Age ──────────────────────────────────────────────────
        int accountAgeDays = user.getCreatedAt() != null
                ? (int) ChronoUnit.DAYS.between(user.getCreatedAt().toLocalDate(),
                        OffsetDateTime.now().toLocalDate())
                : 0;

        // ─── 8. Assemble Response ─────────────────────────────────────────────
        return ProfileAnalysisResponse.builder()
                .username(user.getLogin())
                .name(user.getName())
                .bio(user.getBio())
                .location(user.getLocation())
                .avatarUrl(user.getAvatarUrl())
                .profileUrl(user.getHtmlUrl())
                .followers(user.getFollowers())
                .following(user.getFollowing())
                .publicRepos(user.getPublicRepos())
                .accountAgeDays(accountAgeDays)
                .originalRepos(ownedRepos.size())
                .forkedRepos(repos.size() - ownedRepos.size())
                .totalStars(totalStars)
                .totalForks(totalForks)
                .mostStarredRepo(mostStarred != null ? mostStarred.getName() : null)
                .mostStarredRepoStars(mostStarred != null ? mostStarred.getStargazersCount() : null)
                .mostRecentlyActiveRepo(mostRecentlyActive != null ? mostRecentlyActive.getName() : null)
                .languageDistribution(languageDistribution)
                .topLanguages(topLanguages)
                .detectedSkills(detectedSkills)
                .primaryStrength(primaryStrength)
                .score(scoreResult.totalScore())
                .level(scoreResult.level())
                .scoreBreakdown(scoreResult.breakdown())
                .suggestions(suggestions)
                .build();
    }

    /**
     * Fetches and returns detailed repository insights for a GitHub user.
     *
     * <p>Results are cached under the "repoInsights" cache for 5 minutes.
     *
     * @param username GitHub username
     * @return repository insights
     */
    @Cacheable(value = "repoInsights", key = "#username.toLowerCase()")
    public RepoInsightsResponse getRepositoryInsights(String username) {
        log.info("Fetching repository insights for: {}", username);

        List<GitHubRepoResponse> repos = gitHubApiClient.fetchRepositories(username);

        // Language distribution
        Map<String, Long> languageDistribution = repos.stream()
                .filter(r -> r.getLanguage() != null && !r.getLanguage().isBlank())
                .collect(Collectors.groupingBy(GitHubRepoResponse::getLanguage, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new));

        // Most starred repo
        GitHubRepoResponse mostStarred = repos.stream()
                .max(Comparator.comparingInt(r ->
                        r.getStargazersCount() != null ? r.getStargazersCount() : 0))
                .orElse(null);

        // Most recently active
        GitHubRepoResponse mostRecentlyActive = repos.stream()
                .filter(r -> r.getPushedAt() != null)
                .max(Comparator.comparing(GitHubRepoResponse::getPushedAt))
                .orElse(null);

        int totalStars = repos.stream()
                .mapToInt(r -> r.getStargazersCount() != null ? r.getStargazersCount() : 0)
                .sum();
        int totalForks = repos.stream()
                .mapToInt(r -> r.getForksCount() != null ? r.getForksCount() : 0)
                .sum();
        long originalCount = repos.stream().filter(r -> !r.isFork()).count();

        // Build per-repo summaries
        List<RepoInsightsResponse.RepoSummary> summaries = repos.stream()
                .map(repo -> RepoInsightsResponse.RepoSummary.builder()
                        .name(repo.getName())
                        .description(repo.getDescription())
                        .language(repo.getLanguage())
                        .stars(repo.getStargazersCount())
                        .forks(repo.getForksCount())
                        .fork(repo.isFork())
                        .url(repo.getHtmlUrl())
                        .lastPushedAt(repo.getPushedAt())
                        .topics(repo.getTopics())
                        .build())
                .sorted(Comparator.comparingInt((RepoInsightsResponse.RepoSummary s) ->
                        s.getStars() != null ? s.getStars() : 0).reversed())
                .toList();

        return RepoInsightsResponse.builder()
                .username(username)
                .totalRepos(repos.size())
                .originalRepos((int) originalCount)
                .forkedRepos((int)(repos.size() - originalCount))
                .totalStars(totalStars)
                .totalForks(totalForks)
                .languageDistribution(languageDistribution)
                .mostStarredRepo(mostStarred != null ? mostStarred.getName() : null)
                .mostStarredRepoStars(mostStarred != null ? mostStarred.getStargazersCount() : null)
                .mostRecentlyActiveRepo(mostRecentlyActive != null ? mostRecentlyActive.getName() : null)
                .lastActivityDate(mostRecentlyActive != null ? mostRecentlyActive.getPushedAt() : null)
                .repositories(summaries)
                .build();
    }
}