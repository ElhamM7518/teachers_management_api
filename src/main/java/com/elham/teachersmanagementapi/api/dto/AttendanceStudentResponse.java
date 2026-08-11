package com.elham.teachersmanagementapi.api.dto;

/**
 * Slim student payload for attendance lists (id, name, photo).
 */
public record AttendanceStudentResponse(Long id, String name, String photo) {
}
