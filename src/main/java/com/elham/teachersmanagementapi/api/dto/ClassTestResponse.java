package com.elham.teachersmanagementapi.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

/** Class test response payload. */
public record ClassTestResponse(
        Long id,
        String title,
        LocalDateTime startDateTime,
        LocalDateTime deadlineDateTime,
        @JsonProperty("class_id") Long classId) {
}
