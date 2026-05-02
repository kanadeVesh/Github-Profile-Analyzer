package com.analyzer.github.util;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Utility class for detecting developer skills from programming languages and repo topics.
 *
 * <p>Maps languages → skill categories using a curated, extensible lookup table.
 * Also determines a developer's primary strength based on language distribution.
 */
@Component
public class SkillDetector {

    /**
     * Language → Skill Category mapping.
     * A single language can map to multiple skill areas.
     */
    private static final Map<String, List<String>> LANGUAGE_SKILL_MAP = new LinkedHashMap<>() {{
        // JVM Ecosystem
        put("Java",         List.of("Backend Development", "Enterprise Java", "Spring Framework"));
        put("Kotlin",       List.of("Backend Development", "Android Development", "JVM"));
        put("Scala",        List.of("Backend Development", "Big Data", "Functional Programming"));
        put("Groovy",       List.of("Backend Development", "Scripting", "JVM"));

        // Frontend
        put("JavaScript",   List.of("Frontend Development", "Full Stack", "Node.js"));
        put("TypeScript",   List.of("Frontend Development", "Full Stack", "Type-Safe Programming"));
        put("HTML",         List.of("Frontend Development", "Web Development"));
        put("CSS",          List.of("Frontend Development", "UI/UX"));
        put("Vue",          List.of("Frontend Development", "SPA Development"));
        put("Svelte",       List.of("Frontend Development", "SPA Development"));

        // Scripting / Data
        put("Python",       List.of("Data Science", "Machine Learning", "Scripting", "Automation"));
        put("R",            List.of("Data Science", "Statistical Analysis"));
        put("Julia",        List.of("Data Science", "Scientific Computing"));
        put("Jupyter Notebook", List.of("Data Science", "Machine Learning"));
        put("MATLAB",       List.of("Scientific Computing", "Data Analysis"));

        // Systems Programming
        put("C",            List.of("Systems Programming", "Embedded Systems", "Low-Level Programming"));
        put("C++",          List.of("Systems Programming", "Game Development", "Performance Computing"));
        put("Rust",         List.of("Systems Programming", "WebAssembly", "Safe Concurrency"));
        put("Go",           List.of("Backend Development", "Cloud Native", "Microservices"));
        put("Zig",          List.of("Systems Programming", "Low-Level Programming"));

        // Mobile
        put("Swift",        List.of("iOS Development", "Apple Ecosystem", "Mobile Development"));
        put("Objective-C",  List.of("iOS Development", "Apple Ecosystem", "Mobile Development"));
        put("Dart",         List.of("Mobile Development", "Flutter", "Cross-Platform"));

        // DevOps / Infrastructure
        put("Shell",        List.of("DevOps", "Shell Scripting", "Linux/Unix"));
        put("Bash",         List.of("DevOps", "Shell Scripting", "Linux/Unix"));
        put("PowerShell",   List.of("DevOps", "Windows Automation"));
        put("Dockerfile",   List.of("DevOps", "Containerization", "Docker"));
        put("HCL",          List.of("DevOps", "Infrastructure as Code", "Terraform"));

        // .NET Ecosystem
        put("C#",           List.of("Backend Development", ".NET Ecosystem", "Game Development"));
        put("F#",           List.of("Functional Programming", ".NET Ecosystem"));
        put("VB.NET",       List.of("Backend Development", ".NET Ecosystem"));

        // Database / Query Languages
        put("PLpgSQL",      List.of("Database Development", "PostgreSQL"));
        put("PLSQL",        List.of("Database Development", "Oracle"));
        put("SQL",          List.of("Database Development", "Data Engineering"));

        // Web / Markup
        put("PHP",          List.of("Backend Development", "Web Development", "CMS Development"));
        put("Ruby",         List.of("Backend Development", "Web Development", "Rails"));
        put("Elixir",       List.of("Backend Development", "Distributed Systems", "Functional Programming"));
        put("Erlang",       List.of("Distributed Systems", "Functional Programming", "Telecom"));
        put("Haskell",      List.of("Functional Programming", "Academic Programming"));
        put("Clojure",      List.of("Functional Programming", "Backend Development"));
        put("Lua",          List.of("Game Development", "Scripting", "Embedded"));

        // Blockchain
        put("Solidity",     List.of("Blockchain Development", "Smart Contracts", "Ethereum"));
        put("Move",         List.of("Blockchain Development", "Smart Contracts"));
    }};

    /**
     * Domain area → Primary strength label.
     */
    private static final Map<String, String> STRENGTH_CATEGORY_MAP = Map.of(
            "Backend Development",   "Backend Development",
            "Frontend Development",  "Frontend Development",
            "Data Science",          "Data Science & ML",
            "Machine Learning",      "Data Science & ML",
            "Systems Programming",   "Systems Programming",
            "Mobile Development",    "Mobile Development",
            "DevOps",                "DevOps & Infrastructure",
            "Blockchain Development","Blockchain Development",
            "Functional Programming","Functional Programming",
            "Full Stack",            "Full Stack Development"
    );

    /**
     * Derives a list of unique skills from a collection of programming languages.
     *
     * @param languages languages used across repositories
     * @return deduplicated, ordered list of skill categories
     */
    public List<String> detectSkills(Collection<String> languages) {
        return languages.stream()
                .filter(Objects::nonNull)
                .filter(lang -> LANGUAGE_SKILL_MAP.containsKey(lang))
                .flatMap(lang -> LANGUAGE_SKILL_MAP.get(lang).stream())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Determines the primary technical strength based on the top languages used.
     *
     * @param topLanguages ordered list of top languages (most-used first)
     * @return human-readable primary strength label
     */
    public String determinePrimaryStrength(List<String> topLanguages) {
        for (String language : topLanguages) {
            List<String> skills = LANGUAGE_SKILL_MAP.get(language);
            if (skills == null || skills.isEmpty()) continue;

            // Look up the first skill in the strength category map
            for (String skill : skills) {
                for (Map.Entry<String, String> entry : STRENGTH_CATEGORY_MAP.entrySet()) {
                    if (skill.contains(entry.getKey())) {
                        return entry.getValue();
                    }
                }
            }
        }

        return "General Software Development";  // Fallback
    }
}