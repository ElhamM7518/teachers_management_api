package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/** Mirrors Flutter createClassAttendance(classId, date). */
public record CreateClassAttendanceRequest(@NotNull LocalDate date) {
}
