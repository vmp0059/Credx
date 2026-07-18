package com.credx.jobmatching.parser.resumeparser.service;

import com.credx.jobmatching.parser.resumeparser.dto.ResumeParseResponse;
import com.credx.jobmatching.parser.resumeparser.util.RegexUtil;
import com.credx.jobmatching.parser.resumeparser.util.SkillDictionaryUtil;
import com.credx.jobmatching.parser.resumeparser.util.TextNormalizationUtil;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;

@Service
@RequiredArgsConstructor
public class ResumeParserService {

    public ResumeParseResponse parsePdf(MultipartFile pdfFile) {
        String rawText = extractText(pdfFile);
        String normalized = TextNormalizationUtil.normalize(rawText);
        String cleaned = TextNormalizationUtil.cleanUnnecessaryText(normalized);

        List<String> skills = SkillDictionaryUtil.extractSkills(cleaned);

        String experience = extractExperience(cleaned);
        String education = extractBlock(cleaned, RegexUtil.EDUCATION_BLOCK_PATTERN);
        String cgpa = extractCgpa(cleaned);

        List<String> certifications = extractCertifications(cleaned);
        String requirements = extractBlock(cleaned, RegexUtil.REQUIREMENTS_BLOCK_PATTERN);

        List<String> projects = extractProjects(cleaned);

        return new ResumeParseResponse(
                skills,
                projects,
                experience,
                education,
                cgpa,
                certifications,
                requirements
        );
    }

    private String extractText(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return "";
        }

        try (PDDocument doc = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(doc);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String extractExperience(String text) {
        Matcher m = RegexUtil.EXPERIENCE_YEARS_PATTERN.matcher(text);
        if (m.find()) {
            return cleanup(m.group(0));
        }
        return null;
    }

    private String extractCgpa(String text) {
        Matcher m = RegexUtil.CGPA_PATTERN.matcher(text);
        if (m.find()) {
            return cleanup(m.group(1));
        }
        return null;
    }

    private String extractBlock(String text, java.util.regex.Pattern pattern) {
        Matcher m = pattern.matcher(text);
        if (m.find()) {
            String captured = m.group(1);
            captured = cleanup(captured);
            if (captured != null && captured.length() > 1500) {
                captured = captured.substring(0, 1500) + "...";
            }
            return captured;
        }
        return null;
    }

    private List<String> extractCertifications(String text) {
        String block = extractBlock(text, RegexUtil.CERTIFICATIONS_BLOCK_PATTERN);
        if (block == null) {
            return List.of();
        }

        // Split by commas/semicolons/newlines.
        String[] parts = block.split("[,;\\n]+\\s*");
        List<String> out = new ArrayList<>();
        for (String p : parts) {
            String c = cleanup(p);
            if (c != null && !c.isBlank()) {
                out.add(c);
            }
        }
        return List.copyOf(out);
    }

    private List<String> extractProjects(String text) {
        String block = extractBlock(text, RegexUtil.PROJECTS_BLOCK_PATTERN);
        if (block == null) {
            return List.of();
        }

        // Heuristic: treat lines as projects when bullet-like.
        String[] lines = block.split("\\n+");
        List<String> out = new ArrayList<>();
        for (String line : lines) {
            String l = cleanup(line);
            if (l == null || l.isBlank()) {
                continue;
            }
            // If line looks like a project title or starts with bullet.
            if (l.startsWith("-")) {
                out.add(l.substring(1).trim());
            } else if (l.length() <= 120 && (l.contains("project") || l.contains("built") || l.contains("developed"))) {
                out.add(l);
            }
        }
        if (out.isEmpty()) {
            // Fallback: return a single summarized entry.
            out.add(block.length() > 500 ? block.substring(0, 500) + "..." : block);
        }
        return List.copyOf(out);
    }

    private String cleanup(String value) {
        if (value == null) {
            return null;
        }
        String cleaned = value.replaceAll("\\s+", " ").trim();
        if (cleaned.isBlank()) {
            return null;
        }
        cleaned = cleaned.toLowerCase(Locale.ROOT);
        cleaned = cleaned.replaceAll("[\\s,;:.]+$", "");
        return cleaned;
    }
}

