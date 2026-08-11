package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Mirrors Flutter GradingTitleModel (without nested items on write). */
public record GradingTitleRequest(
        @NotNull Long classId,
        @NotBlank String title,
        @NotNull BigDecimal coefficient,
        @NotNull Integer colorIndex) {
}
