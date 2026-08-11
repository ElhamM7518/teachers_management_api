package com.elham.teachersmanagementapi.repository;

import com.elham.teachersmanagementapi.domain.entity.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByCreatedById(Long createdById);

    Optional<Student> findByIdAndCreatedById(Long id, Long createdById);

    boolean existsByIdAndCreatedById(Long id, Long createdById);
}
