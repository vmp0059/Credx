package com.credx.jobmatching.matching.service;

import com.credx.jobmatching.common.enums.JobStatus;
import com.credx.jobmatching.common.enums.UserRole;
import com.credx.jobmatching.common.exception.ResourceNotFoundException;
import com.credx.jobmatching.job.entity.Job;
import com.credx.jobmatching.job.repository.JobRepository;
import com.credx.jobmatching.matching.dto.MatchResponse;
import com.credx.jobmatching.matching.skill.SkillCatalog;
import com.credx.jobmatching.skill.entity.StudentSkill;
import com.credx.jobmatching.skill.repository.StudentSkillRepository;
import com.credx.jobmatching.student.entity.Student;
import com.credx.jobmatching.student.repository.StudentRepository;
import com.credx.jobmatching.user.entity.User;
import com.credx.jobmatching.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The CredX matching engine.
 *
 * <p>Given the signed-in student and every OPEN job, it computes an explainable
 * Match Score (0–100) as a weighted sum of four independent sub-scores:
 * skill fit, role fit, location fit, and experience fit. Everything is computed
 * in this JVM from data we own — there are no outbound/third-party API calls.
 */
@Service
@RequiredArgsConstructor
public class MatchingService {

    // Weighted Sum Model — skills dominate; location and experience are tie-breakers.
    private static final double W_SKILL = 0.50;
    private static final double W_ROLE = 0.20;
    private static final double W_LOCATION = 0.15;
    private static final double W_EXPERIENCE = 0.15;

    private final JobRepository jobRepository;
    private final StudentRepository studentRepository;
    private final StudentSkillRepository studentSkillRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<MatchResponse> getMatchesForStudent(String email) {
        Student student = getRequiredStudentProfile(email);

        List<String> studentSkills = studentSkillRepository
                .findByStudentIdOrderBySkill_NameAsc(student.getId())
                .stream()
                .map(StudentSkill::getSkill)
                .map(s -> s.getName().trim())
                .filter(n -> !n.isEmpty())
                .toList();

        List<Job> openJobs = jobRepository.findByStatusOrderByPostedAtDesc(JobStatus.OPEN);

        List<MatchResponse> matches = new ArrayList<>();
        for (Job job : openJobs) {
            matches.add(score(student, studentSkills, job));
        }
        matches.sort(Comparator.comparingInt(MatchResponse::matchScore).reversed());
        return matches;
    }

    private MatchResponse score(Student student, List<String> studentSkills, Job job) {
        boolean remote = isRemote(job);

        // --- Skill fit: how many of the job's detected skills the student already has.
        List<String> jobSkills = SkillCatalog.detectSkills(safe(job.getTitle()) + " " + safe(job.getDescription()));
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String jobSkill : jobSkills) {
            if (studentHasSkill(studentSkills, jobSkill)) {
                matched.add(jobSkill);
            } else {
                missing.add(jobSkill);
            }
        }
        int skillScore;
        if (jobSkills.isEmpty()) {
            skillScore = 55; // job lists nothing recognizable — stay neutral
        } else {
            skillScore = (int) Math.round(100.0 * matched.size() / jobSkills.size());
        }

        // --- Role fit: overlap between the student's preferred role and the job title.
        int roleScore = roleScore(student.getPreferredRole(), safe(job.getTitle()));

        // --- Location fit.
        int locationScore = locationScore(student, job, remote);

        // --- Experience fit vs. the job's minimum.
        int experienceScore = experienceScore(student.getExperienceYears(), job.getMinExperienceYears());

        int matchScore = (int) Math.round(
                W_SKILL * skillScore
                        + W_ROLE * roleScore
                        + W_LOCATION * locationScore
                        + W_EXPERIENCE * experienceScore
        );
        matchScore = clamp(matchScore);

        return MatchResponse.builder()
                .jobId(job.getId())
                .title(job.getTitle())
                .companyName(job.getCompanyName())
                .location(job.getLocation())
                .employmentType(job.getEmploymentType())
                .minExperienceYears(job.getMinExperienceYears())
                .degreeRequired(job.getDegreeRequired())
                .description(job.getDescription())
                .applyUrl(job.getApplyUrl())
                .remote(remote)
                .matchScore(matchScore)
                .skillScore(clamp(skillScore))
                .roleScore(clamp(roleScore))
                .locationScore(clamp(locationScore))
                .experienceScore(clamp(experienceScore))
                .matchedSkills(matched)
                .missingSkills(missing)
                .postedAt(job.getPostedAt())
                .build();
    }

    // ---- sub-score helpers -------------------------------------------------

    private boolean studentHasSkill(List<String> studentSkills, String jobSkill) {
        String target = normalize(jobSkill);
        Set<String> targetTokens = alnumTokens(target);
        for (String s : studentSkills) {
            String sn = normalize(s);
            if (sn.equals(target)) {
                return true; // exact match (covers short/special skills: go, c++, c#, sql)
            }
            // Otherwise require a shared, meaningful token so "java" does NOT match "javascript".
            Set<String> shared = alnumTokens(sn);
            shared.retainAll(targetTokens);
            if (shared.stream().anyMatch(t -> t.length() >= 3)) {
                return true;
            }
        }
        return false;
    }

    private static Set<String> alnumTokens(String value) {
        Set<String> out = new LinkedHashSet<>();
        for (String part : normalize(value).split("[^a-z0-9]+")) {
            if (!part.isEmpty()) {
                out.add(part);
            }
        }
        return out;
    }

    private int roleScore(String preferredRole, String jobTitle) {
        if (preferredRole == null || preferredRole.isBlank()) {
            return 60; // no preference stated — neutral
        }
        Set<String> roleTokens = tokens(preferredRole);
        Set<String> titleTokens = tokens(jobTitle);
        roleTokens.removeAll(STOP_WORDS);
        if (roleTokens.isEmpty()) {
            return 60;
        }
        long overlap = roleTokens.stream().filter(titleTokens::contains).count();
        if (overlap == 0) {
            return 25;
        }
        double ratio = (double) overlap / roleTokens.size();
        return clamp((int) Math.round(45 + ratio * 55)); // 45..100
    }

    private int locationScore(Student student, Job job, boolean remote) {
        if (remote) {
            return 100;
        }
        String pref = firstNonBlank(student.getPreferredLocation(), student.getLocation());
        String jobLoc = safe(job.getLocation());
        if (pref == null || pref.isBlank() || jobLoc.isBlank()) {
            return 60; // unknown on one side — neutral
        }
        Set<String> prefTokens = tokens(pref);
        Set<String> jobTokens = tokens(jobLoc);
        prefTokens.removeAll(STOP_WORDS);
        long overlap = prefTokens.stream().filter(jobTokens::contains).count();
        if (overlap > 0) {
            return 100;
        }
        return 40;
    }

    private int experienceScore(BigDecimal studentYears, BigDecimal jobMinYears) {
        double have = studentYears == null ? 0 : studentYears.doubleValue();
        double need = jobMinYears == null ? 0 : jobMinYears.doubleValue();
        if (need <= 0) {
            return 100; // no minimum
        }
        if (have >= need) {
            return 100;
        }
        double gap = need - have;
        return clamp((int) Math.round(100 - gap * 25)); // each missing year costs 25 pts
    }

    private boolean isRemote(Job job) {
        String loc = normalize(safe(job.getLocation()));
        String type = normalize(safe(job.getEmploymentType()));
        return loc.contains("remote") || type.contains("remote");
    }

    // ---- text utilities ----------------------------------------------------

    private static final Set<String> STOP_WORDS = Set.of(
            "engineer", "developer", "intern", "internship", "junior", "senior",
            "and", "the", "a", "an", "of", "for", "in", "at", "role", "job"
    );

    private static Set<String> tokens(String value) {
        Set<String> out = new LinkedHashSet<>();
        for (String part : normalize(value).split("[^a-z0-9]+")) {
            if (part.length() > 1) {
                out.add(part);
            }
        }
        return out;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).trim();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a;
        }
        return b;
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }

    // ---- current-user resolution (mirrors StudentService) ------------------

    private Student getRequiredStudentProfile(String email) {
        User user = userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() != UserRole.ROLE_STUDENT) {
            throw new AccessDeniedException("Only students can view matches");
        }
        if (!user.isActive()) {
            throw new AccessDeniedException("User account is disabled");
        }
        return studentRepository.findByUserEmail(user.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile is not completed"));
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
