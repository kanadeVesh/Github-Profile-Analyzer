package com.analyzer.github.util;

import com.analyzer.github.dto.response.GitHubRepoResponse;
import com.analyzer.github.dto.response.GitHubUserResponse;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
//import java.util.Map;

/**
 * Generates personalized, actionable recommendations based on GitHub profile analysis.
 *
 * <p>Recommendations are triggered by specific thresholds. Each recommendation
 * appears only once regardless of how many rules match.
 */
@Component
public class RecommendationEngine {

    /**
     * Generates a list of improvement suggestions for a GitHub user.
     *
     * @param user       GitHub user profile data
     * @param repos      user's repositories
     * @param topLanguages top languages used by the user
     * @param score      computed developer score
     * @return up to 6 actionable, non-redundant recommendations
     */
    public List<String> generateRecommendations(
            GitHubUserResponse user,
            List<GitHubRepoResponse> repos,
            List<String> topLanguages,
            int score) {

        List<String> suggestions = new ArrayList<>();

        // ─── Profile Completeness ─────────────────────────────────────────────
        if (user.getBio() == null || user.getBio().isBlank()) {
            suggestions.add("Add a professional bio to your GitHub profile — it increases discoverability.");
        }
        if (user.getLocation() == null || user.getLocation().isBlank()) {
            suggestions.add("Add your location to your profile to connect with local developer communities.");
        }
        if (user.getBlog() == null || user.getBlog().isBlank()) {
            suggestions.add("Link your portfolio or personal website to showcase your work beyond GitHub.");
        }

        // ─── Repository Quantity ─────────────────────────────────────────────
        int repoCount = user.getPublicRepos() != null ? user.getPublicRepos() : 0;
        if (repoCount < 5) {
            suggestions.add("Create more public repositories — aim for at least 5 to demonstrate breadth.");
        } else if (repoCount < 15) {
            suggestions.add("Consider publishing more side projects — 15+ repos signal an active builder.");
        }

        // ─── Repository Quality ──────────────────────────────────────────────
        long reposWithDescriptions = repos.stream()
                .filter(r -> r.getDescription() != null && !r.getDescription().isBlank())
                .count();
        double descriptionRatio = repoCount > 0 ? (double) reposWithDescriptions / repoCount : 0;
        if (descriptionRatio < 0.5) {
            suggestions.add("Add descriptions to your repositories — " +
                    "at least half should have a clear one-line summary.");
        }

//        long reposWithReadme = repos.stream()
//                .filter(r -> r.getSize() != null && r.getSize() > 1)  // Rough proxy for non-empty repo
//                .count();
        if (reposWithDescriptions < 3) {
            suggestions.add("Improve README documentation — well-documented projects attract contributors and employers.");
        }

        // ─── Activity & Consistency ──────────────────────────────────────────
        OffsetDateTime lastPush = repos.stream()
                .filter(r -> r.getPushedAt() != null)
                .map(GitHubRepoResponse::getPushedAt)
                .max(OffsetDateTime::compareTo)
                .orElse(null);

        if (lastPush != null) {
            long daysSinceLastPush = ChronoUnit.DAYS.between(lastPush, OffsetDateTime.now());
            if (daysSinceLastPush > 180) {
                suggestions.add("Your profile has been inactive for " + (daysSinceLastPush / 30) +
                        " months. Regular commits significantly improve your developer score.");
            } else if (daysSinceLastPush > 60) {
                suggestions.add("Improve commit consistency — daily or weekly contributions keep your profile active.");
            }
        } else {
            suggestions.add("Start committing regularly — even small commits help build your activity graph.");
        }

        // ─── Language Diversity ──────────────────────────────────────────────
        if (topLanguages.size() < 2) {
            suggestions.add("Diversify your language portfolio — knowing 2–3 languages makes you a stronger engineer.");
        }

        boolean hasBackend  = topLanguages.stream().anyMatch(l ->
                List.of("Java", "Python", "Go", "Node.js", "C#", "Ruby", "PHP", "Kotlin").contains(l));
        boolean hasFrontend = topLanguages.stream().anyMatch(l ->
                List.of("JavaScript", "TypeScript", "HTML", "CSS", "Vue", "Svelte").contains(l));
        boolean hasScripting = topLanguages.stream().anyMatch(l ->
                List.of("Shell", "Bash", "Python", "PowerShell").contains(l));

        if (hasBackend && !hasFrontend) {
            suggestions.add("Add frontend projects (JavaScript/TypeScript/React) to demonstrate full-stack capability.");
        }
        if (hasFrontend && !hasBackend) {
            suggestions.add("Add backend projects to complement your frontend skills and become a full-stack developer.");
        }
        if (!hasScripting) {
            suggestions.add("Learn shell scripting or Python for automation — it's highly valued in DevOps and backend roles.");
        }

        // ─── Community Engagement ────────────────────────────────────────────
        int followers = user.getFollowers() != null ? user.getFollowers() : 0;
        int following = user.getFollowing() != null ? user.getFollowing() : 0;

        if (followers < 10 && repoCount > 5) {
            suggestions.add("Engage with the community by starring repos, following developers, and contributing to open source.");
        }
        if (following < 5) {
            suggestions.add("Follow more developers in your domain — it keeps you updated and increases your network.");
        }

        // ─── Open Source Contributions ───────────────────────────────────────
        long forkedRepos = repos.stream().filter(GitHubRepoResponse::isFork).count();
        if (forkedRepos == 0 && repoCount > 3) {
            suggestions.add("Contribute to open source projects — even small bug fixes improve your credibility.");
        }

        // ─── Topics / Tags ───────────────────────────────────────────────────
        long reposWithTopics = repos.stream()
                .filter(r -> r.getTopics() != null && !r.getTopics().isEmpty())
                .count();
        if (reposWithTopics < 3) {
            suggestions.add("Add topic tags to your repositories — they improve discoverability in GitHub search.");
        }

        // Limit to top 6 most relevant suggestions
        return suggestions.stream().limit(6).toList();
    }
}