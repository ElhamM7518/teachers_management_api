package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Mirrors Flutter GradingItemModel. */
public record GradingItemRequest(
        @NotNull Long gradingTitleId,
        @NotBlank String title,
        @NotNull BigDecimal coefficient) {
}
