package com.example.club.dto.Attendance;

import jakarta.validation.constraints.NotBlank;

public record AttendanceUpdateRequest(
        @NotBlank(message = "출석 상태를 입력해주세요")
        String status
) {
}
