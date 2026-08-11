package com.elham.teachersmanagementapi.api.dto;

import com.elham.teachersmanagementapi.domain.enums.GradeInputType;
import java.util.List;

public record SchoolClassResponse(
        Long id,
        String name,
        String photoUrl,
        GradeInputType gradeInputType,
        String description,
        List<ClassScheduleResponse> schedules,
        List<StudentResponse> students) {
}
