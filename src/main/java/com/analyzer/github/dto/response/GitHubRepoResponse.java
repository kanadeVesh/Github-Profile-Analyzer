package com.analyzer.github.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * Maps the raw JSON response from GitHub's GET /users/{username}/repos API.
 * Represents a single repository in the list.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GitHubRepoResponse {

    private Long id;
    private String name;

    @JsonProperty("full_name")
    private String fullName;

    @JsonProperty("html_url")
    private String htmlUrl;

    private String description;

    @JsonProperty("fork")
    private boolean fork;

    private String language;

    @JsonProperty("stargazers_count")
    private Integer stargazersCount;

    @JsonProperty("watchers_count")
    private Integer watchersCount;

    @JsonProperty("forks_count")
    private Integer forksCount;

    @JsonProperty("open_issues_count")
    private Integer openIssuesCount;

    @JsonProperty("size")
    private Integer size;  // in KB

    @JsonProperty("default_branch")
    private String defaultBranch;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    @JsonProperty("updated_at")
    private OffsetDateTime updatedAt;

    @JsonProperty("pushed_at")
    private OffsetDateTime pushedAt;

    @JsonProperty("topics")
    private java.util.List<String> topics;
}