package com.elham.teachersmanagementapi.api.dto;

import java.math.BigDecimal;

public record GradingItemResponse(
        Long id, Long gradingTitleId, String title, BigDecimal coefficient) {
}
