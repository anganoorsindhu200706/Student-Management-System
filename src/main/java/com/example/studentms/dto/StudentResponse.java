package com.example.studentms.dto;

public record StudentResponse(
        Long id,
        String name,
        String email,
        String profileAddress,
        String profilePhone,
        int enrolledCourseCount
) {
}