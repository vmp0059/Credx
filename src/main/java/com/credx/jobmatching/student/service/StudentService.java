package com.credx.jobmatching.student.service;

import com.credx.jobmatching.common.enums.SkillSource;
import com.credx.jobmatching.common.enums.UserRole;
import com.credx.jobmatching.common.exception.FileStorageException;
import com.credx.jobmatching.common.exception.ResourceNotFoundException;
import com.credx.jobmatching.resume.dto.ResumeResponse;
import com.credx.jobmatching.resume.entity.Resume;
import com.credx.jobmatching.resume.repository.ResumeRepository;
import com.credx.jobmatching.skill.dto.SkillRequest;
import com.credx.jobmatching.skill.dto.SkillResponse;
import com.credx.jobmatching.skill.entity.Skill;
import com.credx.jobmatching.skill.entity.StudentSkill;
import com.credx.jobmatching.skill.repository.SkillRepository;
import com.credx.jobmatching.skill.repository.StudentSkillRepository;
import com.credx.jobmatching.student.dto.CgpaUpdateRequest;
import com.credx.jobmatching.student.dto.EducationUpdateRequest;
import com.credx.jobmatching.student.dto.ExperienceUpdateRequest;
import com.credx.jobmatching.student.dto.PreferredLocationUpdateRequest;
import com.credx.jobmatching.student.dto.SocialLinksUpdateRequest;
import com.credx.jobmatching.student.dto.StudentProfileRequest;
import com.credx.jobmatching.student.dto.StudentResponse;
import com.credx.jobmatching.student.entity.Student;
import com.credx.jobmatching.student.repository.StudentRepository;
import com.credx.jobmatching.user.entity.User;
import com.credx.jobmatching.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudentService {

    private static final Set<String> ALLOWED_RESUME_EXTENSIONS = Set.of("pdf", "doc", "docx");

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final SkillRepository skillRepository;
    private final StudentSkillRepository studentSkillRepository;
    private final ResumeRepository resumeRepository;

    @Value("${app.upload.resume-dir}")
    private String resumeUploadDir;

    @Transactional(readOnly = true)
    public StudentResponse getProfile(String email) {
        Student student = getRequiredStudentProfile(email);
        return toStudentResponse(student);
    }

    @Transactional
    public StudentResponse completeOrUpdateProfile(String email, StudentProfileRequest request) {
        User user = getStudentUser(email);
        Student student = studentRepository.findByUserEmail(user.getEmail())
                .orElseGet(() -> {
                    Student created = new Student();
                    created.setUser(user);
                    return created;
                });

        student.setFullName(clean(request.fullName()));
        student.setPhone(clean(request.phone()));
        student.setLocation(clean(request.location()));
        student.setDegree(clean(request.degree()));
        student.setUniversity(clean(request.university()));
        student.setGraduationYear(request.graduationYear());
        student.setCgpa(request.cgpa());
        student.setExperienceYears(request.experienceYears());
        student.setPreferredRole(clean(request.preferredRole()));
        student.setPreferredLocation(clean(request.preferredLocation()));
        student.setGithubUrl(clean(request.githubUrl()));
        student.setLinkedinUrl(clean(request.linkedinUrl()));
        student.setProfileSummary(clean(request.profileSummary()));

        return toStudentResponse(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse updateExperience(String email, ExperienceUpdateRequest request) {
        Student student = getRequiredStudentProfile(email);
        student.setExperienceYears(request.experienceYears());
        return toStudentResponse(student);
    }

    @Transactional
    public StudentResponse updateEducation(String email, EducationUpdateRequest request) {
        Student student = getRequiredStudentProfile(email);
        student.setDegree(clean(request.degree()));
        student.setUniversity(clean(request.university()));
        student.setGraduationYear(request.graduationYear());
        return toStudentResponse(student);
    }

    @Transactional
    public StudentResponse updateCgpa(String email, CgpaUpdateRequest request) {
        Student student = getRequiredStudentProfile(email);
        student.setCgpa(request.cgpa());
        return toStudentResponse(student);
    }

    @Transactional
    public StudentResponse updatePreferredLocation(String email, PreferredLocationUpdateRequest request) {
        Student student = getRequiredStudentProfile(email);
        student.setPreferredLocation(clean(request.preferredLocation()));
        return toStudentResponse(student);
    }

    @Transactional
    public StudentResponse updateSocialLinks(String email, SocialLinksUpdateRequest request) {
        Student student = getRequiredStudentProfile(email);
        student.setGithubUrl(clean(request.githubUrl()));
        student.setLinkedinUrl(clean(request.linkedinUrl()));
        return toStudentResponse(student);
    }

    @Transactional(readOnly = true)
    public List<SkillResponse> getSkills(String email) {
        Student student = getRequiredStudentProfile(email);
        return getStudentSkills(student.getId());
    }

    @Transactional
    public List<SkillResponse> replaceSkills(String email, List<SkillRequest> requests) {
        Student student = getRequiredStudentProfile(email);
        Map<String, SkillRequest> uniqueRequests = deduplicateSkillRequests(requests);

        studentSkillRepository.deleteByStudentId(student.getId());
        studentSkillRepository.flush();

        List<StudentSkill> studentSkills = new ArrayList<>();
        for (SkillRequest request : uniqueRequests.values()) {
            Skill skill = findOrCreateSkill(request);

            StudentSkill studentSkill = new StudentSkill();
            studentSkill.setStudent(student);
            studentSkill.setSkill(skill);
            studentSkill.setProficiency(request.proficiency());
            studentSkill.setSource(SkillSource.MANUAL);
            studentSkills.add(studentSkill);
        }

        studentSkillRepository.saveAll(studentSkills);
        return getStudentSkills(student.getId());
    }

    @Transactional
    public SkillResponse addOrUpdateSkill(String email, SkillRequest request) {
        Student student = getRequiredStudentProfile(email);
        Skill skill = findOrCreateSkill(request);

        StudentSkill studentSkill = studentSkillRepository.findByStudentIdAndSkillId(student.getId(), skill.getId())
                .orElseGet(() -> {
                    StudentSkill created = new StudentSkill();
                    created.setStudent(student);
                    created.setSkill(skill);
                    created.setSource(SkillSource.MANUAL);
                    return created;
                });

        studentSkill.setProficiency(request.proficiency());
        return toSkillResponse(studentSkillRepository.save(studentSkill));
    }

    @Transactional
    public void deleteSkill(String email, UUID skillId) {
        Student student = getRequiredStudentProfile(email);
        studentSkillRepository.findByStudentIdAndSkillId(student.getId(), skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Student skill not found"));
        studentSkillRepository.deleteByStudentIdAndSkillId(student.getId(), skillId);
    }

    @Transactional
    public ResumeResponse uploadResume(String email, MultipartFile file) {
        Student student = getRequiredStudentProfile(email);
        validateResume(file);

        String originalFileName = sanitizeFileName(file.getOriginalFilename());
        String extension = getExtension(originalFileName);
        String storedFileName = UUID.randomUUID() + "." + extension;

        try {
            Path studentDir = Paths.get(resumeUploadDir, student.getId().toString()).toAbsolutePath().normalize();
            Files.createDirectories(studentDir);

            Path target = studentDir.resolve(storedFileName).normalize();
            if (!target.startsWith(studentDir)) {
                throw new FileStorageException("Invalid resume file path");
            }

            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            Resume resume = new Resume();
            resume.setStudent(student);
            resume.setFileName(originalFileName);
            resume.setFileUrl(target.toString());

            return toResumeResponse(resumeRepository.save(resume));
        } catch (IOException ex) {
            throw new FileStorageException("Could not store resume file", ex);
        }
    }

    @Transactional(readOnly = true)
    public List<ResumeResponse> getResumes(String email) {
        Student student = getRequiredStudentProfile(email);
        return resumeRepository.findByStudentIdOrderByUploadedAtDesc(student.getId())
                .stream()
                .map(this::toResumeResponse)
                .toList();
    }

    private User getStudentUser(String email) {
        User user = userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() != UserRole.ROLE_STUDENT) {
            throw new AccessDeniedException("Only students can access this resource");
        }

        if (!user.isActive()) {
            throw new AccessDeniedException("User account is disabled");
        }

        return user;
    }

    private Student getRequiredStudentProfile(String email) {
        User user = getStudentUser(email);
        return studentRepository.findByUserEmail(user.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile is not completed"));
    }

    private Skill findOrCreateSkill(SkillRequest request) {
        String skillName = clean(request.name());
        return skillRepository.findByNameIgnoreCase(skillName)
                .orElseGet(() -> {
                    Skill skill = new Skill();
                    skill.setName(skillName);
                    skill.setCategory(clean(request.category()));
                    return skillRepository.save(skill);
                });
    }

    private Map<String, SkillRequest> deduplicateSkillRequests(List<SkillRequest> requests) {
        Map<String, SkillRequest> unique = new LinkedHashMap<>();
        for (SkillRequest request : requests) {
            unique.put(clean(request.name()).toLowerCase(Locale.ROOT), request);
        }
        return unique;
    }

    private List<SkillResponse> getStudentSkills(UUID studentId) {
        return studentSkillRepository.findByStudentIdOrderBySkill_NameAsc(studentId)
                .stream()
                .map(this::toSkillResponse)
                .toList();
    }

    private void validateResume(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Resume file is required");
        }

        String fileName = sanitizeFileName(file.getOriginalFilename());
        String extension = getExtension(fileName);
        if (!ALLOWED_RESUME_EXTENSIONS.contains(extension)) {
            throw new FileStorageException("Only PDF, DOC, and DOCX resumes are allowed");
        }
    }

    private String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new FileStorageException("Resume file name is required");
        }

        String sanitized = Paths.get(fileName).getFileName().toString();
        return sanitized.replaceAll("[^a-zA-Z0-9._ -]", "_");
    }

    private String getExtension(String fileName) {
        int index = fileName.lastIndexOf('.');
        if (index < 0 || index == fileName.length() - 1) {
            throw new FileStorageException("Resume file must have a valid extension");
        }
        return fileName.substring(index + 1).toLowerCase(Locale.ROOT);
    }

    private StudentResponse toStudentResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getUser().getId(),
                student.getUser().getEmail(),
                student.getFullName(),
                student.getPhone(),
                student.getLocation(),
                student.getDegree(),
                student.getUniversity(),
                student.getGraduationYear(),
                student.getCgpa(),
                student.getExperienceYears(),
                student.getPreferredRole(),
                student.getPreferredLocation(),
                student.getGithubUrl(),
                student.getLinkedinUrl(),
                student.getProfileSummary(),
                getStudentSkills(student.getId()),
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }

    private SkillResponse toSkillResponse(StudentSkill studentSkill) {
        Skill skill = studentSkill.getSkill();
        return new SkillResponse(
                skill.getId(),
                skill.getName(),
                skill.getCategory(),
                studentSkill.getProficiency(),
                studentSkill.getSource()
        );
    }

    private ResumeResponse toResumeResponse(Resume resume) {
        return new ResumeResponse(
                resume.getId(),
                resume.getFileName(),
                resume.getFileUrl(),
                resume.getUploadedAt()
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
