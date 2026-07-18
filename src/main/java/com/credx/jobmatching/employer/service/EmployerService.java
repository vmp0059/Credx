package com.credx.jobmatching.employer.service;

import com.credx.jobmatching.application.entity.Application;
import com.credx.jobmatching.application.repository.ApplicationRepository;
import com.credx.jobmatching.common.enums.JobSource;
import com.credx.jobmatching.common.enums.JobStatus;
import com.credx.jobmatching.common.enums.UserRole;
import com.credx.jobmatching.common.exception.ResourceNotFoundException;
import com.credx.jobmatching.employer.dto.ApplicantResponse;
import com.credx.jobmatching.employer.dto.EmployerProfileRequest;
import com.credx.jobmatching.employer.dto.EmployerResponse;
import com.credx.jobmatching.employer.entity.Employer;
import com.credx.jobmatching.employer.repository.EmployerRepository;
import com.credx.jobmatching.job.dto.JobRequest;
import com.credx.jobmatching.job.dto.JobResponse;
import com.credx.jobmatching.job.entity.Job;
import com.credx.jobmatching.job.repository.JobRepository;
import com.credx.jobmatching.student.entity.Student;
import com.credx.jobmatching.user.entity.User;
import com.credx.jobmatching.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployerService {

    private final UserRepository userRepository;
    private final EmployerRepository employerRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    @Transactional(readOnly = true)
    public EmployerResponse getCompany(String email) {
        Employer employer = getRequiredEmployerProfile(email);
        return toEmployerResponse(employer);
    }

    @Transactional
    public EmployerResponse createOrUpdateCompany(String email, EmployerProfileRequest request) {
        User user = getEmployerUser(email);
        Employer employer = employerRepository.findByUserEmail(user.getEmail())
                .orElseGet(() -> {
                    Employer created = new Employer();
                    created.setUser(user);
                    return created;
                });

        employer.setCompanyName(clean(request.companyName()));
        employer.setCompanyWebsite(clean(request.companyWebsite()));
        employer.setCompanyLocation(clean(request.companyLocation()));
        employer.setIndustry(clean(request.industry()));
        employer.setContactPerson(clean(request.contactPerson()));
        employer.setCompanyDescription(clean(request.companyDescription()));

        return toEmployerResponse(employerRepository.save(employer));
    }

    @Transactional
    public JobResponse createJob(String email, JobRequest request) {
        Employer employer = getRequiredEmployerProfile(email);

        Job job = new Job();
        applyJobRequest(job, request, employer);
        job.setEmployer(employer);
        job.setCompanyName(employer.getCompanyName());
        job.setSource(JobSource.EMPLOYER);
        job.setStatus(request.status() == null ? JobStatus.OPEN : request.status());

        return toJobResponse(jobRepository.save(job));
    }

    @Transactional
    public JobResponse updateJob(String email, UUID jobId, JobRequest request) {
        Employer employer = getRequiredEmployerProfile(email);
        Job job = getOwnedJob(employer.getId(), jobId);

        applyJobRequest(job, request, employer);
        job.setCompanyName(employer.getCompanyName());
        job.setStatus(request.status() == null ? job.getStatus() : request.status());

        return toJobResponse(job);
    }

    @Transactional
    public void deleteJob(String email, UUID jobId) {
        Employer employer = getRequiredEmployerProfile(email);
        Job job = getOwnedJob(employer.getId(), jobId);
        jobRepository.delete(job);
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getPostedJobs(String email) {
        Employer employer = getRequiredEmployerProfile(email);
        return jobRepository.findByEmployerIdOrderByPostedAtDesc(employer.getId())
                .stream()
                .map(this::toJobResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public JobResponse getPostedJob(String email, UUID jobId) {
        Employer employer = getRequiredEmployerProfile(email);
        return toJobResponse(getOwnedJob(employer.getId(), jobId));
    }

    @Transactional(readOnly = true)
    public List<ApplicantResponse> getApplicants(String email) {
        Employer employer = getRequiredEmployerProfile(email);
        return applicationRepository.findApplicantsByEmployerId(employer.getId())
                .stream()
                .map(this::toApplicantResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicantResponse> getApplicantsForJob(String email, UUID jobId) {
        Employer employer = getRequiredEmployerProfile(email);
        getOwnedJob(employer.getId(), jobId);
        return applicationRepository.findApplicantsByEmployerIdAndJobId(employer.getId(), jobId)
                .stream()
                .map(this::toApplicantResponse)
                .toList();
    }

    private void applyJobRequest(Job job, JobRequest request, Employer employer) {
        job.setTitle(clean(request.title()));
        job.setCompanyName(employer.getCompanyName());
        job.setLocation(clean(request.location()));
        job.setEmploymentType(clean(request.employmentType()));
        job.setMinExperienceYears(request.minExperienceYears());
        job.setDegreeRequired(clean(request.degreeRequired()));
        job.setDescription(clean(request.description()));
        job.setApplyUrl(clean(request.applyUrl()));
    }

    private User getEmployerUser(String email) {
        User user = userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() != UserRole.ROLE_EMPLOYER) {
            throw new AccessDeniedException("Only employers can access this resource");
        }

        if (!user.isActive()) {
            throw new AccessDeniedException("User account is disabled");
        }

        return user;
    }

    private Employer getRequiredEmployerProfile(String email) {
        User user = getEmployerUser(email);
        return employerRepository.findByUserEmail(user.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Company profile is not completed"));
    }

    private Job getOwnedJob(UUID employerId, UUID jobId) {
        return jobRepository.findByIdAndEmployerId(jobId, employerId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found for this employer"));
    }

    private EmployerResponse toEmployerResponse(Employer employer) {
        return new EmployerResponse(
                employer.getId(),
                employer.getUser().getId(),
                employer.getUser().getEmail(),
                employer.getCompanyName(),
                employer.getCompanyWebsite(),
                employer.getCompanyLocation(),
                employer.getIndustry(),
                employer.getContactPerson(),
                employer.getCompanyDescription(),
                employer.getCreatedAt(),
                employer.getUpdatedAt()
        );
    }

    private JobResponse toJobResponse(Job job) {
        return new JobResponse(
                job.getId(),
                job.getEmployer() == null ? null : job.getEmployer().getId(),
                job.getTitle(),
                job.getCompanyName(),
                job.getLocation(),
                job.getEmploymentType(),
                job.getMinExperienceYears(),
                job.getDegreeRequired(),
                job.getDescription(),
                job.getApplyUrl(),
                job.getSource(),
                job.getStatus(),
                job.getPostedAt(),
                job.getCreatedAt(),
                job.getUpdatedAt()
        );
    }

    private ApplicantResponse toApplicantResponse(Application application) {
        Student student = application.getStudent();
        Job job = application.getJob();
        return new ApplicantResponse(
                application.getId(),
                application.getStatus(),
                application.getMatchScore(),
                application.getAppliedAt(),
                job.getId(),
                job.getTitle(),
                student.getId(),
                student.getFullName(),
                student.getUser().getEmail(),
                student.getDegree(),
                student.getUniversity(),
                student.getCgpa(),
                student.getExperienceYears(),
                student.getPreferredLocation(),
                student.getGithubUrl(),
                student.getLinkedinUrl()
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
