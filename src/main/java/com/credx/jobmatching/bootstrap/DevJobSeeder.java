package com.credx.jobmatching.bootstrap;

import com.credx.jobmatching.common.enums.JobSource;
import com.credx.jobmatching.common.enums.JobStatus;
import com.credx.jobmatching.job.entity.Job;
import com.credx.jobmatching.job.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seeds a spread of OPEN demo jobs the first time the app runs against an empty
 * database, so a student sees a realistic range of Match Scores without an
 * employer having to post anything by hand. Runs only when the jobs table is empty.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DevJobSeeder implements CommandLineRunner {

    private final JobRepository jobRepository;

    @Override
    public void run(String... args) {
        if (jobRepository.count() > 0) {
            return;
        }
        log.info("Seeding demo jobs (empty jobs table detected)");

        List<Job> jobs = List.of(
                job("Backend Engineering Intern", "Nimbus Systems", "Remote", "Internship",
                        new BigDecimal("0"), "B.Tech / B.E. (CS or related)",
                        "Join our platform team to build REST APIs in Java and Spring Boot backed by PostgreSQL. "
                                + "You'll containerize services with Docker, deploy to AWS, and work with Kafka for "
                                + "event streaming. Familiarity with Git and JUnit testing is a plus.",
                        "https://example.com/apply/nimbus-backend"),

                job("Full Stack Developer Intern", "Arclight Labs", "Bengaluru, India", "Internship",
                        new BigDecimal("0"), "Any Bachelor's degree",
                        "Work across the stack with React, TypeScript and Node.js on the frontend and a Java "
                                + "Spring Boot API on the backend. Experience with SQL, REST and Git expected. "
                                + "Bonus: Docker and CI/CD exposure.",
                        "https://example.com/apply/arclight-fullstack"),

                job("Data Analyst Intern", "Fieldstone Data", "Austin, TX", "Internship",
                        new BigDecimal("0"), "Bachelor's in Statistics, CS or related",
                        "Analyze product data using SQL and Python (Pandas, NumPy). Build dashboards in Tableau "
                                + "and Power BI, and present findings to stakeholders. Excel proficiency required; "
                                + "exposure to Machine Learning is a plus.",
                        "https://example.com/apply/fieldstone-data"),

                job("Frontend Engineer", "Halcyon Web", "Remote", "Full-time",
                        new BigDecimal("2"), "B.Tech / B.S. in Computer Science",
                        "Build delightful UIs with React, TypeScript, Next.js and Tailwind CSS. Strong HTML and "
                                + "CSS fundamentals required. You'll work closely with Figma designs and ship via CI/CD.",
                        "https://example.com/apply/halcyon-frontend"),

                job("Machine Learning Engineer", "Vantage AI", "San Francisco, CA", "Full-time",
                        new BigDecimal("3"), "M.S. in CS / ML preferred",
                        "Design and train models with Python, PyTorch and TensorFlow. Strong grounding in Machine "
                                + "Learning, Deep Learning and NLP. Deploy on AWS with Docker and Kubernetes. "
                                + "Experience with Spark and Airflow is a plus.",
                        "https://example.com/apply/vantage-ml"),

                job("DevOps Engineer", "Ironclad Cloud", "Remote", "Full-time",
                        new BigDecimal("3"), "Bachelor's in CS or equivalent experience",
                        "Own our infrastructure on AWS and GCP using Terraform and Kubernetes. Build CI/CD "
                                + "pipelines with Jenkins, manage Docker images, and keep Linux fleets healthy. "
                                + "Scripting in Python expected.",
                        "https://example.com/apply/ironclad-devops"),

                job("Java Backend Developer", "Meridian Bank Tech", "Pune, India", "Full-time",
                        new BigDecimal("2"), "B.E. / B.Tech in CS or IT",
                        "Develop secure microservices in Java and Spring Boot with PostgreSQL and Redis. "
                                + "Design REST and GraphQL APIs, integrate with Kafka, and containerize using Docker. "
                                + "Solid Git and JUnit practices required.",
                        "https://example.com/apply/meridian-java"),

                job("Junior Data Scientist", "Northwind Analytics", "New York, NY", "Full-time",
                        new BigDecimal("1"), "Bachelor's in Data Science, Stats or CS",
                        "Turn data into decisions with Python, Pandas and SQL. Build models using Machine Learning "
                                + "techniques, visualize with Tableau, and communicate results. Exposure to Spark and "
                                + "cloud (AWS) is a bonus.",
                        "https://example.com/apply/northwind-ds"),

                job("Mobile App Developer Intern", "Cobalt Apps", "Remote", "Internship",
                        new BigDecimal("0"), "Any Bachelor's degree",
                        "Build cross-platform apps with React Native and TypeScript. Consume REST APIs, manage "
                                + "state, and ship with CI/CD. Familiarity with Git and basic Node.js tooling expected.",
                        "https://example.com/apply/cobalt-mobile")
        );

        jobRepository.saveAll(jobs);
        log.info("Seeded {} demo jobs", jobs.size());
    }

    private Job job(String title, String company, String location, String employmentType,
                    BigDecimal minExperienceYears, String degreeRequired, String description, String applyUrl) {
        Job job = new Job();
        job.setTitle(title);
        job.setCompanyName(company);
        job.setLocation(location);
        job.setEmploymentType(employmentType);
        job.setMinExperienceYears(minExperienceYears);
        job.setDegreeRequired(degreeRequired);
        job.setDescription(description);
        job.setApplyUrl(applyUrl);
        job.setSource(JobSource.EMPLOYER);
        job.setStatus(JobStatus.OPEN);
        return job;
    }
}
