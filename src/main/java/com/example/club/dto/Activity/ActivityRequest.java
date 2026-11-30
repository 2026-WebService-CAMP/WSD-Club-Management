package com.example.club.dto.Activity;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record ActivityRequest(
        @NotBlank(message = "제목을 입력해주세요")
        String title,

        String description,

        LocalDate activityDate,

        String location,

        String reportContent
) {
}
