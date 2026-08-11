package com.elham.teachersmanagementapi.repository;

import com.elham.teachersmanagementapi.domain.entity.GradingTitle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GradingTitleRepository extends JpaRepository<GradingTitle, Long> {

    List<GradingTitle> findBySchoolClassId(Long classId);
}
