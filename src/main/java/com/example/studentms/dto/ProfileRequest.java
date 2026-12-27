package com.example.studentms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
        @NotBlank @Size(max = 250) String address,
        @NotBlank @Size(max = 20) String phoneNumber
) {
}