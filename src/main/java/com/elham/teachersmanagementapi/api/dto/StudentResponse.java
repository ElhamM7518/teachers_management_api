package com.elham.teachersmanagementapi.api.dto;

public record StudentResponse(Long id, String name, String photoUrl,
                              String phoneNumber,
                              String parentPhoneNumber,
                              String description) {
}
