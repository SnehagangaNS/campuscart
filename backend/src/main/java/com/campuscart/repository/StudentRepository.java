package com.campuscart.repository;

import com.campuscart.entity.Role;
import com.campuscart.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByStudentIdIgnoreCase(String studentId);
    long countByRole(Role role);
    List<Student> findAllByOrderByCreatedAtDesc();
}
