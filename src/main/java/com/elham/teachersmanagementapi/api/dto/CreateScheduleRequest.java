package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record CreateScheduleRequest(
        @NotNull LocalDateTime datetime,
        @NotNull @Min(1) Integer duration,
        @NotNull @Min(1) @Max(7) Integer weekday) {
}
