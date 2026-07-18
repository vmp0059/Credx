package com.credx.jobmatching.matching.skill;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * A local technology vocabulary and the logic to detect which of these skills a
 * block of free text (a job description, or a résumé) mentions.
 *
 * <p>This is the single source of truth shared by the matching engine and the
 * résumé parser, so a skill read off a résumé uses the exact same canonical
 * label the matcher looks for. Everything is in-process — no external service.
 */
public final class SkillCatalog {

    private SkillCatalog() {
    }

    /** Each entry's first token is the canonical label; the rest are aliases. */
    private static final List<List<String>> SKILL_VOCAB = List.of(
            List.of("Java"), List.of("Spring Boot", "springboot", "spring"), List.of("Kotlin"),
            List.of("Python"), List.of("Django"), List.of("Flask"), List.of("FastAPI"),
            List.of("JavaScript", "js"), List.of("TypeScript", "ts"), List.of("Node.js", "nodejs", "node"),
            List.of("React", "reactjs"), List.of("Angular", "angularjs"), List.of("Vue", "vuejs"),
            List.of("HTML"), List.of("CSS"), List.of("Tailwind"), List.of("Next.js", "nextjs"),
            List.of("Go", "golang"), List.of("Rust"), List.of("C++", "cpp"), List.of("C#", "csharp"),
            List.of(".NET", "dotnet"), List.of("Ruby"), List.of("Rails"), List.of("PHP"), List.of("Laravel"),
            List.of("SQL"), List.of("PostgreSQL", "postgres"), List.of("MySQL"), List.of("MongoDB", "mongo"),
            List.of("Redis"), List.of("Elasticsearch"), List.of("GraphQL"), List.of("REST", "rest api"),
            List.of("Docker"), List.of("Kubernetes", "k8s"), List.of("AWS"), List.of("Azure"), List.of("GCP"),
            List.of("Terraform"), List.of("CI/CD", "cicd"), List.of("Jenkins"), List.of("Git"),
            List.of("Kafka"), List.of("RabbitMQ"), List.of("Spark"), List.of("Hadoop"), List.of("Airflow"),
            List.of("Pandas"), List.of("NumPy"), List.of("TensorFlow"), List.of("PyTorch"),
            List.of("Machine Learning", "ml"), List.of("Deep Learning"), List.of("NLP"),
            List.of("Data Analysis"), List.of("Tableau"), List.of("Power BI", "powerbi"), List.of("Excel"),
            List.of("Figma"), List.of("Linux"), List.of("Microservices"), List.of("Selenium"), List.of("JUnit")
    );

    /** Detect every catalog skill mentioned anywhere in {@code rawText}. */
    public static List<String> detectSkills(String rawText) {
        String text = normalize(rawText);
        Set<String> found = new LinkedHashSet<>();
        for (List<String> entry : SKILL_VOCAB) {
            String canonical = entry.get(0);
            for (String token : entry) {
                if (containsTerm(text, token)) {
                    found.add(canonical);
                    break;
                }
            }
        }
        return new ArrayList<>(found);
    }

    private static boolean containsTerm(String normalizedText, String term) {
        String t = normalize(term);
        if (t.isEmpty()) {
            return false;
        }
        // Word-boundary match for alphanumeric terms so "go" does not match "google".
        if (t.chars().allMatch(c -> Character.isLetterOrDigit(c) || c == ' ')) {
            Pattern p = Pattern.compile("(?<![a-z0-9])" + Pattern.quote(t) + "(?![a-z0-9])");
            return p.matcher(normalizedText).find();
        }
        // Terms with special chars (c++, c#, .net, ci/cd, node.js) — substring is safe enough.
        return normalizedText.contains(t);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).trim();
    }
}
