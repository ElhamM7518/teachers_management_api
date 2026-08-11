package com.elham.teachersmanagementapi.api.dto;

import com.elham.teachersmanagementapi.domain.enums.GradeInputType;
import jakarta.validation.constraints.NotNull;

public record UpdateGradeInputTypeRequest(@NotNull GradeInputType gradeInputType) {
}
