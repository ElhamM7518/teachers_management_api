package com.elham.teachersmanagementapi.api.dto;

import com.elham.teachersmanagementapi.domain.enums.UserRole;

public record UserResponse(Long id, String email, String fullName, UserRole role, String photoUrl) {
}
