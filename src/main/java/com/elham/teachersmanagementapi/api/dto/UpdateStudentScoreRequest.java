package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record UpdateStudentScoreRequest(@NotNull BigDecimal score) {
}
