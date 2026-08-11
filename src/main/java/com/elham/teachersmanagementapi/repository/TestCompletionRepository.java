package com.elham.teachersmanagementapi.repository;

import com.elham.teachersmanagementapi.domain.entity.TestCompletion;
import com.elham.teachersmanagementapi.domain.entity.TestCompletionId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestCompletionRepository extends JpaRepository<TestCompletion, TestCompletionId> {

    List<TestCompletion> findByTestId(Long testId);

    Optional<TestCompletion> findByTestIdAndStudentId(Long testId, Long studentId);

    void deleteByTestId(Long testId);
}
