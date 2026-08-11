package com.elham.teachersmanagementapi.repository;

import com.elham.teachersmanagementapi.domain.entity.GradingItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GradingItemRepository extends JpaRepository<GradingItem, Long> {
}
