package com.elham.teachersmanagementapi.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Mirrors Flutter AttendanceModel used by updateStudentAttendanceStatus.
 */
public record AttendanceRequest(
        Long id,
        @NotNull Boolean isPresent,
        @NotNull LocalDate date,
        @NotNull @JsonProperty("class_id") Long classId,
        @NotNull @JsonProperty("student_id") Long studentId) {
}
