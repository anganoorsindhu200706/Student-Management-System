package com.example.studentms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClubRequest(@NotBlank @Size(max = 100) String name) {
}
