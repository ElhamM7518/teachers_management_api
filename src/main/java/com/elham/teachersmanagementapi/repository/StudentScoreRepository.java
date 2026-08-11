package com.elham.teachersmanagementapi.repository;

import com.elham.teachersmanagementapi.domain.entity.StudentScore;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentScoreRepository extends JpaRepository<StudentScore, Long> {

    List<StudentScore> findByStudentId(Long studentId);

    Optional<StudentScore> findByGradingTitleIdAndGradingItemIdAndStudentId(
            Long gradingTitleId, Long gradingItemId, Long studentId);

    Optional<StudentScore> findByGradingItemIdAndStudentId(Long gradingItemId, Long studentId);
}
