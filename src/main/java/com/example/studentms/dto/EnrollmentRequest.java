package com.example.studentms.dto;

import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EnrollmentRequest(
        @PastOrPresent LocalDate enrolledOn,
        @Size(max = 5) String grade
) {
}
