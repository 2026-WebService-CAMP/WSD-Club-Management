package com.example.club.dto.Attendance;

import jakarta.validation.constraints.*;
public record AttendanceCreateRequest(
        @NotNull(message = "학번을 입력해주세요")
        Long memberId,

        @NotBlank(message = "출석 상태를 입력해주세요")
        String status
) {
}
