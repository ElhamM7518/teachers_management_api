package com.elham.teachersmanagementapi.api.dto;

/**
 * Slim student payload matching Flutter attendance list query
 * (id, name, photo) — not the full StudentResponse.
 */
public record AttendanceStudentResponse(Long id, String name, String photo) {
}
