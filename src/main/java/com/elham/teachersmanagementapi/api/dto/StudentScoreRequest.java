package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Mirrors Flutter StudentScoreModel write fields (coefficient is read from item). */
public record StudentScoreRequest(
        @NotNull Long gradingTitleId,
        @NotNull Long gradingItemId,
        @NotNull Long studentId,
        @NotNull BigDecimal score) {
}
