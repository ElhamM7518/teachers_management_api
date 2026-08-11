package com.elham.teachersmanagementapi.api.dto;

/**
 * Student row for test details screen.
 * Flutter returns testCompleted as 0/1 int; we expose boolean + keep photo field name.
 */
public record TestStudentResponse(
        Long id,
        String name,
        String photo,
        String phoneNumber,
        Boolean testCompleted) {
}
