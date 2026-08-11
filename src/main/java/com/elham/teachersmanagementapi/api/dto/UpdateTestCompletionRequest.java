package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateTestCompletionRequest(@NotNull Boolean isCompleted) {
}
