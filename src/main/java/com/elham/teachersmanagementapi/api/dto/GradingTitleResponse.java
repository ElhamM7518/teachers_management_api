package com.elham.teachersmanagementapi.api.dto;

import java.math.BigDecimal;
import java.util.List;

/** Grading title response including nested grading items. */
public record GradingTitleResponse(
        Long id,
        Long classId,
        String title,
        BigDecimal coefficient,
        Integer colorIndex,
        List<GradingItemResponse> gradingItems) {
}
