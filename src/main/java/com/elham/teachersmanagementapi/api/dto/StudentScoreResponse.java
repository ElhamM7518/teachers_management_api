package com.elham.teachersmanagementapi.api.dto;

import java.math.BigDecimal;

/** Mirrors Flutter StudentScoreModel. */
public record StudentScoreResponse(
        Long id,
        Long gradingTitleId,
        Long gradingItemId,
        Long studentId,
        BigDecimal score,
        BigDecimal coefficient) {
}
