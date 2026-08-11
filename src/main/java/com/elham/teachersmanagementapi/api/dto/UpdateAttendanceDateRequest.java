package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/** Request body for renaming a class attendance date. */
public record UpdateAttendanceDateRequest(
        @NotNull LocalDate oldDate, @NotNull LocalDate newDate) {
}
