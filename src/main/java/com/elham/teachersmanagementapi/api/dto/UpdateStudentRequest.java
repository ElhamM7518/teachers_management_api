package com.elham.teachersmanagementapi.api.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateStudentRequest(@NotBlank String name,
                                   String phoneNumber,
                                   String parentPhoneNumber,
                                   String description) {
}