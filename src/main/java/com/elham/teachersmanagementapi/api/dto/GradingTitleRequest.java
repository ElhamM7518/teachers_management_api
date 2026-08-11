package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Request body for creating or updating a grading title (without nested items). */
public record GradingTitleRequest(
        @NotNull Long classId,
        @NotBlank String title,
        @NotNull BigDecimal coefficient,
        @NotNull Integer colorIndex) {
}
