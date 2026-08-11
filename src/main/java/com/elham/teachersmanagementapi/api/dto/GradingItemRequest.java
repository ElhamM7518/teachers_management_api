package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Request body for creating or updating a grading item. */
public record GradingItemRequest(
        @NotNull Long gradingTitleId,
        @NotBlank String title,
        @NotNull BigDecimal coefficient) {
}
