package com.elham.teachersmanagementapi.api.dto;

/**
 * Student row for a test details view, including completion flag and photo field.
 */
public record TestStudentResponse(
        Long id,
        String name,
        String photo,
        String phoneNumber,
        Boolean testCompleted) {
}
