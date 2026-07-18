package com.credx.jobmatching.resume.service;

import com.credx.jobmatching.common.exception.FileStorageException;
import com.credx.jobmatching.matching.skill.SkillCatalog;
import com.credx.jobmatching.resume.dto.ResumeSkillsResponse;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * Reads an uploaded résumé and returns the skills it mentions, entirely in-process:
 * PDF text is extracted with Apache PDFBox, plain text is read as UTF-8, and skills
 * are detected with the shared {@link SkillCatalog}. No external service is called.
 */
@Service
@RequiredArgsConstructor
public class ResumeSkillService {

    public ResumeSkillsResponse extractSkills(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Please choose a résumé file to upload");
        }

        String text = isPdf(file) ? extractPdfText(file) : extractPlainText(file);
        List<String> skills = SkillCatalog.detectSkills(text);
        return new ResumeSkillsResponse(file.getOriginalFilename(), skills.size(), skills);
    }

    private boolean isPdf(MultipartFile file) {
        String name = file.getOriginalFilename();
        String type = file.getContentType();
        return (name != null && name.toLowerCase(Locale.ROOT).endsWith(".pdf"))
                || "application/pdf".equalsIgnoreCase(type);
    }

    private String extractPdfText(MultipartFile file) {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(document);
        } catch (IOException e) {
            throw new FileStorageException("Could not read the PDF résumé. Please try another file.");
        }
    }

    private String extractPlainText(MultipartFile file) {
        try {
            return new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new FileStorageException("Could not read the résumé file.");
        }
    }
}
