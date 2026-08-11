package com.elham.teachersmanagementapi.api.dto;

import java.time.LocalDateTime;

public record ClassScheduleResponse(
        Long id,
        LocalDateTime datetime,
        Integer duration,
        Integer weekday) {
}
