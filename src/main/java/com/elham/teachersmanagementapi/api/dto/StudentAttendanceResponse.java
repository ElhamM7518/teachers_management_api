package com.elham.teachersmanagementapi.api.dto;

import java.util.Map;

/**
 * Mirrors Flutter StudentAttendanceModel:
 * { student, attendances: { "yyyy-MM-dd": AttendanceModel } }
 */
public record StudentAttendanceResponse(
        AttendanceStudentResponse student, Map<String, AttendanceResponse> attendances) {
}
