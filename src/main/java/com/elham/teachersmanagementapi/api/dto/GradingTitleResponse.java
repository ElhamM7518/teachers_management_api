package com.elham.teachersmanagementapi.api.dto;

import java.math.BigDecimal;
import java.util.List;

/** Mirrors Flutter GradingTitleModel including nested gradingItems. */
public record GradingTitleResponse(
        Long id,
        Long classId,
        String title,
        BigDecimal coefficient,
        Integer colorIndex,
        List<GradingItemResponse> gradingItems) {
}
