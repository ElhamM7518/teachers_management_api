package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Request body for creating a student score (coefficient comes from the grading item). */
public record StudentScoreRequest(
        @NotNull Long gradingTitleId,
        @NotNull Long gradingItemId,
        @NotNull Long studentId,
        @NotNull BigDecimal score) {
}
