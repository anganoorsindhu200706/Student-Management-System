

package com.example.studentms.dto;

import java.time.LocalDate;

public record EnrollmentResponse(
        Long id,
        Long studentId,
        Long courseId,
        String courseTitle,
        LocalDate enrolledOn,
        String grade
) {
}
