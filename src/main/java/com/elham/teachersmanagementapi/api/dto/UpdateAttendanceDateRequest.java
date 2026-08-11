package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/** Mirrors Flutter updateClassAttendanceDate(oldDate, newDate). */
public record UpdateAttendanceDateRequest(
        @NotNull LocalDate oldDate, @NotNull LocalDate newDate) {
}
