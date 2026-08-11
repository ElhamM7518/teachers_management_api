package com.elham.teachersmanagementapi.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/** Mirrors Flutter TestModel JSON. */
public record ClassTestRequest(
        @NotBlank String title,
        @NotNull LocalDateTime startDateTime,
        @NotNull LocalDateTime deadlineDateTime,
        @NotNull @JsonProperty("class_id") Long classId) {
}
