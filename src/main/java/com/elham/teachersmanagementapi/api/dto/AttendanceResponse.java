package com.elham.teachersmanagementapi.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Mirrors Flutter AttendanceModel JSON shape for easier remote integration.
 * Flutter fields: id?, isPresent, date, class_id, student_id
 */
public record AttendanceResponse(
        Long id,
        boolean isPresent,
        LocalDate date,
        @JsonProperty("class_id") Long classId,
        @JsonProperty("student_id") Long studentId) {
}
