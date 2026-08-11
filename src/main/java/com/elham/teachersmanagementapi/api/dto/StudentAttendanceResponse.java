package com.elham.teachersmanagementapi.api.dto;

import java.util.Map;

/**
 * Student with attendance map keyed by date string ({@code yyyy-MM-dd}).
 */
public record StudentAttendanceResponse(
        AttendanceStudentResponse student, Map<String, AttendanceResponse> attendances) {
}
