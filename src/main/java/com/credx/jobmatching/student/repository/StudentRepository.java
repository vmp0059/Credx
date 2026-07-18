package com.credx.jobmatching.student.repository;

import com.credx.jobmatching.student.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StudentRepository extends JpaRepository<Student, UUID> {

    Optional<Student> findByUserEmail(String email);

    boolean existsByUserEmail(String email);
}
