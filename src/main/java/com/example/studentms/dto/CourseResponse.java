package com.example.studentms.dto;

import java.math.BigDecimal;

public record CourseResponse(Long id, String title, BigDecimal fee) {
}
