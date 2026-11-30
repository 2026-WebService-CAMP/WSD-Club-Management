package com.example.club.dto.Activity;

import java.time.LocalDate;

public record ActivityResponse(
        Long id,
        String title,
        String description,
        LocalDate activityDate,
        String location,
        String reportContent
) {
}
