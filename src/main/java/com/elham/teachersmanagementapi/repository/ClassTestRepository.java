package com.elham.teachersmanagementapi.repository;

import com.elham.teachersmanagementapi.domain.entity.ClassTest;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassTestRepository extends JpaRepository<ClassTest, Long> {

    List<ClassTest> findBySchoolClassId(Long classId);

    List<ClassTest> findBySchoolClassOwnerId(Long ownerId);

    java.util.Optional<ClassTest> findByIdAndSchoolClassOwnerId(Long id, Long ownerId);
}
