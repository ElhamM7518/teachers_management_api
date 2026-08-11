package com.elham.teachersmanagementapi.api.dto;

import com.elham.teachersmanagementapi.domain.enums.GradeInputType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record UpdateSchoolClassRequest(
        @NotBlank String name,
        @NotNull GradeInputType gradeInputType,
        String description,
        @Valid List<CreateScheduleRequest> schedules) {
}
