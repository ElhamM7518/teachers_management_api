package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/** Request body for creating attendance for a class on a date. */
public record CreateClassAttendanceRequest(@NotNull LocalDate date) {
}
