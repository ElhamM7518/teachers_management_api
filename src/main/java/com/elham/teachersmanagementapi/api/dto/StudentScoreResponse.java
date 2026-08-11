package com.elham.teachersmanagementapi.api.dto;

import java.math.BigDecimal;

/** Student score response payload. */
public record StudentScoreResponse(
        Long id,
        Long gradingTitleId,
        Long gradingItemId,
        Long studentId,
        BigDecimal score,
        BigDecimal coefficient) {
}
